package ar.edu.utn.frba.ddsi.autenticacion.controllers;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RefreshRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RegisterRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.TokenResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.PerfilNoPermitidoException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.UsuarioYaExisteException;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.services.interfaces.LoginService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private static final Logger log = LoggerFactory.getLogger(AuthController.class);
  private final LoginService loginService;
  private final JwtUtil jwtUtil;

  public AuthController(LoginService loginService, JwtUtil jwtUtil) {
    this.loginService = loginService;
    this.jwtUtil = jwtUtil;
  }

  @PostMapping
  public ResponseEntity<AuthResponse> loginApi(@RequestBody LoginRequest loginRequest) {
    try {
      String username = loginRequest.getUsername();
      String password = loginRequest.getPassword();

      if (username == null || username.trim().isEmpty() ||
              password == null || password.trim().isEmpty()) {
        return ResponseEntity.badRequest().build();
      }

      Usuario usuario = loginService.autenticarUsuario(username, password);
      String accessToken = loginService.generarAccessToken(usuario);
      String refreshToken = loginService.generarRefreshToken(username);

      AuthResponse response = AuthResponse.builder()
              .accessToken(accessToken)
              .refreshToken(refreshToken)
              .nombre(usuario.getNombre())
              .build();

      log.info("El usuario {} inició sesión.", username);
      return ResponseEntity.ok(response);
    } catch (ResourceNotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @PostMapping({"/register", "/registrar"})
  public ResponseEntity<AuthResponse> registrar(@RequestBody RegisterRequest registerRequest) {
    try {
      if (registerRequest == null ||
              (registerRequest.getUsername() == null && registerRequest.getMail() == null)) {
        return ResponseEntity.badRequest().build();
      }

      AuthResponse response = loginService.registrarUsuario(registerRequest);
      log.info("Registro de usuario exitoso en autenticacion-service para {}",
              registerRequest.getMail() != null ? registerRequest.getMail() : registerRequest.getUsername());
      return ResponseEntity.ok(response);
    } catch (UsuarioYaExisteException e) {
      log.info("Registro omitido: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.CONFLICT).build();
    } catch (Exception e) {
      log.error("Error al registrar usuario en autenticacion-service", e);
      return ResponseEntity.badRequest().build();
    }
  }

  @PostMapping("/google")
  public ResponseEntity<?> loginGoogle(@RequestBody GoogleLoginRequest request) {
    try {
      if (request == null || request.getIdToken() == null || request.getIdToken().trim().isEmpty()) {
        return ResponseEntity.badRequest().build();
      }

      AuthResponse response = loginService.autenticarConGoogle(request.getIdToken(), request.getPerfil());
      log.info("Autenticación con Google exitosa.");
      return ResponseEntity.ok(response);
    } catch (ResourceNotFoundException e) {
      log.warn("Usuario de Google no registrado: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    } catch (PerfilNoPermitidoException e) {
      log.warn("Registro con Google rechazado: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      log.error("Error en autenticación con Google", e);
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
  }

  @PostMapping("/refresh")
  public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
    try {
      Claims claims = jwtUtil.parsearClaims(request.getRefreshToken());

      if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
        return ResponseEntity.badRequest().build();
      }

      String username = claims.getSubject();
      String newAccessToken = loginService.generarAccessTokenPorUsername(username);
      TokenResponse response = new TokenResponse(newAccessToken, request.getRefreshToken());

      return ResponseEntity.ok(response);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @GetMapping("/user/roles-permisos")
  public ResponseEntity<UserRolesPermissionsDTO> getUserRolesAndPermissions(Authentication authentication) {
    try {
      String username = authentication.getName();
      UserRolesPermissionsDTO response = loginService.obtenerRolesYPermisosUsuario(username);
      return ResponseEntity.ok(response);
    } catch (ResourceNotFoundException e) {
      log.error("Usuario no encontrado", e);
      return ResponseEntity.notFound().build();
    } catch (Exception e) {
      log.error("Error al obtener roles y permisos del usuario", e);
      return ResponseEntity.badRequest().build();
    }
  }
  // Público a propósito: quien llega desde el mail todavía no tiene sesión.
  // Lo que lo autoriza es el token del link, que vence a las 48 h y se borra al usarlo
  @PostMapping("/activar")
  public ResponseEntity<?> activarCuenta(@RequestBody Map<String, String> body) {
    String token = body.get("token");
    String password = body.get("password");
    if (token == null || token.isBlank() || password == null || password.length() < 6) {
      return ResponseEntity.badRequest()
              .body(Map.of("error", "Falta el token o la contraseña tiene menos de 6 caracteres"));
    }
    try {
      return ResponseEntity.ok(loginService.activarCuenta(token, password));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.GONE).body(Map.of("error", e.getMessage()));
    }
  }
}
