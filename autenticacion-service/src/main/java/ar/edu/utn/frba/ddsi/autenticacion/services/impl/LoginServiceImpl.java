package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.exceptions.UsuarioYaExisteException;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RegisterRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ResourceNotFoundException;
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

import java.util.UUID;

@Service
public class LoginServiceImpl implements LoginService {

  private final UsuarioRepository usuarioRepository;
  private final RolRepository rolRepository;
  private final BCryptPasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;
  private final GoogleAuthServiceImpl googleAuthService;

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

    // Asignar IDs de perfil específicos si fueron provistos
    if (request.getIdDonante() != null) {
      usuario.setDonanteId(request.getIdDonante());
    }
    Long entidadId = request.getIdEntidadBeneficiaria() != null
            ? request.getIdEntidadBeneficiaria()
            : request.getIdEntidad();
    if (entidadId != null) {
      usuario.setEntidadId(entidadId);
    }
    if (request.getIdRepartidor() != null) {
      usuario.setRepartidorId(request.getIdRepartidor());
    }
    if (request.getIdAdmin() != null) {
      usuario.setAdminId(request.getIdAdmin());
    }

    usuario = usuarioRepository.save(usuario);

    String accessToken = jwtUtil.generarAccessToken(usuario);
    String refreshToken = jwtUtil.generarRefreshToken(usuario.getMail());

    return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .nombre(usuario.getNombre())
            .build();
  }

  @Override
  @Transactional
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

      String nombreRol = perfil.toUpperCase();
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

    return UserRolesPermissionsDTO.builder()
            .username(usuario.getMail())
            .rol(usuario.getRol())
            .permisos(usuario.getRol().getPermisos().stream().toList())
            .build();
  }
}
