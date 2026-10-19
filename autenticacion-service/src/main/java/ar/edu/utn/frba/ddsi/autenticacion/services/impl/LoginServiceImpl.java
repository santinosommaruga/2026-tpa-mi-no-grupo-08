package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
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
  public AuthResponse autenticarConGoogle(String idToken, String perfil) throws Exception {
    // 1. Validar el idToken con Google
    GoogleIdToken.Payload payload = googleAuthService.verificarToken(idToken);
    String email = payload.getEmail();
    String nombre = (String) payload.get("name");

    // 2. Buscar si el usuario ya existe en la BD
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
