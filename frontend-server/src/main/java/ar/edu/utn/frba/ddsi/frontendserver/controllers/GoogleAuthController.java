package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.frontendserver.services.impl.AutenticacionApiService;
import ar.edu.utn.frba.ddsi.frontendserver.utils.JwtClaimsReader;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class GoogleAuthController {

    private static final Logger log = LoggerFactory.getLogger(GoogleAuthController.class);

    private final AutenticacionApiService autenticacionApiService;
    private final JwtClaimsReader jwtClaimsReader;

    public GoogleAuthController(AutenticacionApiService autenticacionApiService, JwtClaimsReader jwtClaimsReader) {
        this.autenticacionApiService = autenticacionApiService;
        this.jwtClaimsReader = jwtClaimsReader;
    }

    @PostMapping("/google")
    public ResponseEntity<?> loginWithGoogle(@RequestBody GoogleLoginRequest request, HttpServletRequest httpRequest) {
        try {
            if (request == null || request.getIdToken() == null || request.getIdToken().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "idToken no proporcionado"));
            }

            // 1. Validar idToken contra el Backend (donaciones-service)
            AuthResponse authResponse = autenticacionApiService.loginGoogle(request.getIdToken());

            if (authResponse == null || authResponse.getAccessToken() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Error de autenticación con Google"));
            }

            // 2. Extraer información del usuario desde las claims del JWT
            Claims claims = jwtClaimsReader.leerClaims(authResponse.getAccessToken());
            String username = claims.getSubject();
            String rol = jwtClaimsReader.obtenerRol(claims);
            List<String> permisos = jwtClaimsReader.obtenerPermisos(claims);

            // 3. Almacenar variables de sesión
            HttpSession session = httpRequest.getSession(true);
            session.setAttribute("accessToken", authResponse.getAccessToken());
            session.setAttribute("refreshToken", authResponse.getRefreshToken());
            session.setAttribute("username", username);
            session.setAttribute("rol", rol);
            session.setAttribute("permisos", permisos);
            session.setAttribute("idDonante", jwtClaimsReader.obtenerDonanteId(claims));
            session.setAttribute("idEntidadBeneficiaria", jwtClaimsReader.obtenerEntidadId(claims));

            // 4. Establecer la autenticación en el SecurityContext de Spring Security
            List<GrantedAuthority> authorities = new ArrayList<>();
            if (rol != null && !rol.isBlank()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
            }
            if (permisos != null) {
                permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
            }

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
            SecurityContext sc = SecurityContextHolder.createEmptyContext();
            sc.setAuthentication(auth);
            SecurityContextHolder.setContext(sc);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, sc);

            log.info("Social Login exitoso para el usuario {}", username);

            return ResponseEntity.ok(Map.of(
                    "redirectUrl", "/admin/dashboard",
                    "username", username
            ));

        } catch (Exception e) {
            log.error("Error procesando Social Login con Google: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Error al validar el token de Google"));
        }
    }
}
