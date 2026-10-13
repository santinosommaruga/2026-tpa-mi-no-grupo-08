package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.auth;

import ar.edu.utn.frba.ddsi.donaciones.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.auth.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.auth.RefreshRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.auth.TokenResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.LoginService;
import ar.edu.utn.frba.ddsi.donaciones.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final LoginService loginService;
    private final JwtUtil jwtUtil;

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
                    .build();

            log.info("El usuario {} está logueado.", username);

            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> loginGoogle(@RequestBody GoogleLoginRequest request) {
        try {
            if (request == null || request.getIdToken() == null || request.getIdToken().trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            AuthResponse response = loginService.autenticarConGoogle(request.getIdToken());
            log.info("Inicio de sesión social con Google exitoso.");
            return ResponseEntity.ok(response);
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
}
