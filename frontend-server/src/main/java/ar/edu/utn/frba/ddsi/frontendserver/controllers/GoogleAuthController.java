package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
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
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controlador para Social Login y Registro con Google (Frontend Server).
 * Valida el ID Token de Google invocando a autenticacion-service,
 * recupera los claims del JWT (rol, permisos, idDonante, idEntidad, idAdmin, idRepartidor)
 * y establece la sesión HTTP local en Spring Security.
 */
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

            // 1. Validar idToken y perfil de registro contra autenticacion-service
            AuthResponse authResponse = autenticacionApiService.loginGoogle(request.getIdToken(), request.getPerfil());

            if (authResponse == null || authResponse.getAccessToken() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Error de autenticación con Google"));
            }

            // 2. Extraer claims desde el Access Token JWT devuelto
            Claims claims = jwtClaimsReader.leerClaims(authResponse.getAccessToken());
            String username = claims.getSubject();
            String rol = jwtClaimsReader.obtenerRol(claims);
            List<String> permisos = jwtClaimsReader.obtenerPermisos(claims);
            Long idDonante = jwtClaimsReader.obtenerDonanteId(claims);
            Long idEntidad = jwtClaimsReader.obtenerEntidadId(claims);
            Long idRepartidor = jwtClaimsReader.obtenerRepartidorId(claims);
            Long idAdmin = jwtClaimsReader.obtenerAdminId(claims);

            // 3. Almacenar datos en la sesión HTTP
            HttpSession session = httpRequest.getSession(true);
            session.setAttribute("accessToken", authResponse.getAccessToken());
            session.setAttribute("refreshToken", authResponse.getRefreshToken());
            session.setAttribute("username", username);
            session.setAttribute("rol", rol);
            session.setAttribute("permisos", permisos);
            if (idDonante != null) session.setAttribute("idDonante", idDonante);
            if (idEntidad != null) session.setAttribute("idEntidadBeneficiaria", idEntidad);
            if (idRepartidor != null) session.setAttribute("idRepartidor", idRepartidor);
            if (idAdmin != null) session.setAttribute("idAdmin", idAdmin);

            // 4. Configurar SecurityContext para Spring Security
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

            log.info("Social Login/Register con Google exitoso para usuario: {} (Rol: {})", username, rol);

            // 5. Determinar la URL de redirección según el rol
            String redirectUrl = "/mapa-donaciones.html";
            if ("ADMIN".equalsIgnoreCase(rol)) {
                redirectUrl = "/admin/dashboard";
            } else if ("DONANTE".equalsIgnoreCase(rol)) {
                redirectUrl = "/donante/dashboard";
            } else if ("ENTIDAD".equalsIgnoreCase(rol)) {
                redirectUrl = "/entidad/dashboard";
            }

            return ResponseEntity.ok(Map.of(
                    "redirectUrl", redirectUrl,
                    "username", username,
                    "rol", rol != null ? rol : "DONANTE"
            ));

        } catch (ApiException e) {
            if (e.getStatus() == 404) {
                log.info("Usuario de Google no registrado. Retornando 404 al frontend para derivar a registro-google.html");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no registrado"));
            }
            log.error("Error en API de autenticación: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        } catch (WebClientResponseException.NotFound e) {
            log.info("Usuario de Google no registrado (404 WebClient). Retornando 404 al frontend para derivar a registro-google.html");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no registrado"));
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.info("Usuario de Google no registrado (404 WebClient). Retornando 404 al frontend para derivar a registro-google.html");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no registrado"));
            }
            log.error("Error WebClient en API de autenticación: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("404")) {
                log.info("Usuario de Google no registrado. Retornando 404 al frontend para derivar a registro-google.html");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no registrado"));
            }
            log.error("Error procesando Social Login con Google: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Error al validar el token de Google: " + e.getMessage()));
        }
    }
}
