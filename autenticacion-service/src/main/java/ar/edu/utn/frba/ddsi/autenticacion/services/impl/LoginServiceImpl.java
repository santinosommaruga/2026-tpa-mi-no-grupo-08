package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RegisterRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.PerfilNoPermitidoException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.UsuarioYaExisteException;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Rol;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.RolRepository;
import ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.interfaces.LoginService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.JwtUtil;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class LoginServiceImpl implements LoginService {

  private static final Set<String> PERFILES_PERMITIDOS_REGISTRO_GOOGLE = Set.of("DONANTE", "ENTIDAD");
  private final UsuarioRepository usuarioRepository;
  private final RolRepository rolRepository;
  private final BCryptPasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;
  private final GoogleAuthServiceImpl googleAuthService;
  private static final Duration VIGENCIA_ACTIVACION = Duration.ofHours(24);
  private final SecureRandom random = new SecureRandom();

  public LoginServiceImpl(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          JwtUtil jwtUtil,
                          GoogleAuthServiceImpl googleAuthService) {
    this.usuarioRepository = usuarioRepository;
    this.rolRepository = rolRepository;
    this.jwtUtil = jwtUtil;
    this.googleAuthService = googleAuthService;
    this.passwordEncoder = new BCryptPasswordEncoder();
  }

  @Override
  public Usuario autenticarUsuario(String username, String password) {
    Usuario usuario = usuarioRepository.findByMail(username);

    if (usuario == null) {
      throw new ResourceNotFoundException("Usuario", username);
    }

    if (usuario.getContrasenia() != null && !passwordEncoder.matches(password, usuario.getContrasenia())) {
      throw new InvalidPasswordException(username);
    }

    return usuario;
  }

  @Override
  @Transactional
  public AuthResponse registrarUsuario(RegisterRequest request) {
    if (request == null) {
      throw new IllegalArgumentException("La solicitud de registro no puede ser nula");
    }

    String mail = request.getMail() != null && !request.getMail().isBlank()
            ? request.getMail()
            : request.getUsername();

    if (mail == null || mail.isBlank()) {
      throw new IllegalArgumentException("El correo electrónico es obligatorio");
    }

    Usuario usuario = usuarioRepository.findByMail(mail);

    if (usuario != null && Boolean.TRUE.equals(request.getSoloSiNoExiste())) {
      throw new UsuarioYaExisteException(mail);
    }

    if (usuario == null) {
      usuario = new Usuario();
      usuario.setMail(mail);
    }

    String nombre = request.getNombre();
    if (nombre == null || nombre.isBlank()) {
      nombre = mail.contains("@") ? mail.substring(0, mail.indexOf("@")) : mail;
    }
    usuario.setNombre(nombre);

    if (request.getPassword() != null && !request.getPassword().isBlank()) {
      usuario.setContrasenia(passwordEncoder.encode(request.getPassword()));
    } else if (usuario.getContrasenia() == null) {
      usuario.setContrasenia(passwordEncoder.encode(UUID.randomUUID().toString()));
    }

    String nombreRol = request.getRol() != null ? request.getRol().toUpperCase() : "DONANTE";
    Rol rol = rolRepository.findByNombre(nombreRol);
    if (rol == null) {
      rol = rolRepository.findByNombre("DONANTE");
    }
    if (rol == null) {
      rol = rolRepository.findByID(1L);
    }
    usuario.setRol(rol);

    if (request.getIdDonante() != null) usuario.setDonanteId(request.getIdDonante());
    if (request.getIdEntidadBeneficiaria() != null) usuario.setEntidadId(request.getIdEntidadBeneficiaria());

    String tokenActivacion = generarTokenActivacion(usuario);

    usuario = usuarioRepository.save(usuario);

    if (request.getIdDonante() == null && request.getIdEntidadBeneficiaria() == null) {
      asignarPerfilIdUnico(usuario, nombreRol);
      usuario = usuarioRepository.save(usuario);
    }

    String accessToken = jwtUtil.generarAccessToken(usuario);
    String refreshToken = jwtUtil.generarRefreshToken(usuario.getMail());

    return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .nombre(usuario.getNombre())
            .tokenActivacion(tokenActivacion)
            .build();
  }

  @Override
  @Transactional
  public boolean cambiarPassword(String mail, String nuevaPassword) {
    Usuario usuario = usuarioRepository.findByMail(mail);
    if (usuario == null) {
      throw new ResourceNotFoundException("Usuario", mail);
    }
    usuario.setContrasenia(passwordEncoder.encode(nuevaPassword));

    usuario.setTokenActivacion(null);
    usuario.setTokenActivacionVence(null);

    usuarioRepository.save(usuario);
    return true;
  }

  @Override
  public AuthResponse autenticarConGoogle(String idToken, String perfil) throws Exception {
    GoogleIdToken.Payload payload = googleAuthService.verificarToken(idToken);
    String email = payload.getEmail();
    String nombre = (String) payload.get("name");

    Usuario usuario = usuarioRepository.findByMail(email);

    if (usuario == null) {
      if (perfil == null || perfil.isBlank()) {
        throw new ResourceNotFoundException("Usuario no registrado", email);
      }

      usuario = new Usuario();
      usuario.setNombre(nombre != null ? nombre : email);
      usuario.setMail(email);
      usuario.setContrasenia(passwordEncoder.encode(UUID.randomUUID().toString()));

      // En el registro público solo se pueden elegir estos perfiles.
      // Los administradores (y repartidores) no se autoregistran con Google.
      String nombreRol = perfil.trim().toUpperCase();
      if (!PERFILES_PERMITIDOS_REGISTRO_GOOGLE.contains(nombreRol)) {
        throw new PerfilNoPermitidoException("Perfil no permitido para el registro con Google: " + perfil);
      }
      Rol rol = rolRepository.findByNombre(nombreRol);
      if (rol == null) {
        rol = rolRepository.findByNombre("DONANTE");
      }
      if (rol == null) {
        rol = rolRepository.findByID(1L);
      }
      usuario.setRol(rol);

      usuario = usuarioRepository.save(usuario);
      asignarPerfilIdUnico(usuario, rol.getNombre());
      usuario = usuarioRepository.save(usuario);
    }

    String accessToken = jwtUtil.generarAccessToken(usuario);
    String refreshToken = jwtUtil.generarRefreshToken(usuario.getMail());

    return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .nombre(usuario.getNombre())
            .build();
  }

  private void asignarPerfilIdUnico(Usuario usuario, String nombreRol) {
    usuario.setDonanteId(null);
    usuario.setEntidadId(null);
    usuario.setRepartidorId(null);
    usuario.setAdminId(null);

    Long uniqueId = usuario.getId();

    if ("ADMIN".equalsIgnoreCase(nombreRol)) {
      usuario.setAdminId(uniqueId);
    } else if ("ENTIDAD".equalsIgnoreCase(nombreRol)) {
      usuario.setEntidadId(uniqueId);
    } else if ("REPARTIDOR".equalsIgnoreCase(nombreRol)) {
      usuario.setRepartidorId(uniqueId);
    } else {
      usuario.setDonanteId(uniqueId);
    }
  }

  @Override
  public String generarAccessToken(Usuario usuario) {
    return jwtUtil.generarAccessToken(usuario);
  }

  @Override
  public String generarRefreshToken(String username) {
    return jwtUtil.generarRefreshToken(username);
  }

  @Override
  public String generarAccessTokenPorUsername(String username) {
    Usuario usuario = usuarioRepository.findByMail(username);

    if (usuario == null) {
      throw new ResourceNotFoundException("Usuario", username);
    }

    return jwtUtil.generarAccessToken(usuario);
  }

  @Override
  public UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username) {
    Usuario usuario = usuarioRepository.findByMail(username);

    if (usuario == null) {
      throw new ResourceNotFoundException("Usuario", username);
    }

    Rol rol = usuario.getRol();
    List<Permiso> permisos = (rol != null && rol.getPermisos() != null)
            ? rol.getPermisos().stream().toList()
            : List.of();

    return UserRolesPermissionsDTO.builder()
            .username(usuario.getMail())
            .rol(rol)
            .permisos(permisos)
            .build();
  }
  @Override
  @Transactional
  public AuthResponse activarCuenta(String token, String nuevaPassword) {
    Usuario usuario = usuarioRepository.findByTokenActivacion(hash(token));
    if (usuario == null || usuario.getTokenActivacionVence() == null
            || usuario.getTokenActivacionVence().isBefore(LocalDateTime.now())) {
      throw new IllegalArgumentException("El link es inválido o ya venció");
    }
    usuario.setContrasenia(passwordEncoder.encode(nuevaPassword));
    // Un solo uso: al usarlo se borra, así el mismo link no sirve dos veces
    usuario.setTokenActivacion(null);
    usuario.setTokenActivacionVence(null);
    usuarioRepository.save(usuario);

    return AuthResponse.builder()
            .accessToken(jwtUtil.generarAccessToken(usuario))
            .refreshToken(jwtUtil.generarRefreshToken(usuario.getMail()))
            .nombre(usuario.getNombre())
            .build();
  }

  // Token aleatorio para el link del mail. Al usuario le va el token; en la base solo guardamos su hash
  private String generarTokenActivacion(Usuario usuario) {
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    usuario.setTokenActivacion(hash(token));
    usuario.setTokenActivacionVence(LocalDateTime.now().plus(VIGENCIA_ACTIVACION));
    return token;
  }

  private static String hash(String token) {
    try {
      byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 no disponible", e);
    }
  }
}
