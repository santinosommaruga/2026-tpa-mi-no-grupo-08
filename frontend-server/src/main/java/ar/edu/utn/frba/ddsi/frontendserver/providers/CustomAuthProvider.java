package ar.edu.utn.frba.ddsi.frontendserver.providers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.services.impl.AutenticacionApiService;
import ar.edu.utn.frba.ddsi.frontendserver.utils.JwtClaimsReader;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Proveedor de autenticación para el servidor de Frontend.
 * Autentica credenciales contra el backend (donaciones-service), almacena los JWTs en la HTTP Session (Cookies JSESSIONID),
 * y carga las autoridades (Rol y Permisos) leyendo los claims del JWT para que Spring Security los gestione localmente.
 */
@Component
public class CustomAuthProvider implements AuthenticationProvider {

    private static final Logger log = LoggerFactory.getLogger(CustomAuthProvider.class);

    private final AutenticacionApiService autenticacionApiService;
    private final JwtClaimsReader jwtClaimsReader;

    public CustomAuthProvider(AutenticacionApiService autenticacionApiService, JwtClaimsReader jwtClaimsReader) {
        this.autenticacionApiService = autenticacionApiService;
        this.jwtClaimsReader = jwtClaimsReader;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        try {
            // 1. Invocar al backend para verificar credenciales
            AuthResponse authResponse = autenticacionApiService.login(username, password);

            if (authResponse == null || authResponse.getAccessToken() == null) {
                throw new BadCredentialsException("Usuario o contraseña inválidos");
            }

            log.info("¡Usuario {} autenticado en backend! Guardando tokens en sesión", username);

            // 2. Guardar tokens y username en la sesión HTTP
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();

            request.getSession().setAttribute("accessToken", authResponse.getAccessToken());
            request.getSession().setAttribute("refreshToken", authResponse.getRefreshToken());
            request.getSession().setAttribute("username", username);
            request.getSession().setAttribute("mail", username);
            if (authResponse.getNombre() != null && !authResponse.getNombre().isBlank()) {
                request.getSession().setAttribute("nombre", authResponse.getNombre());
            }

            // 3. Leer claims (rol y permisos) desde el Access Token
            Claims claims = jwtClaimsReader.leerClaims(authResponse.getAccessToken());
            String rol = jwtClaimsReader.obtenerRol(claims);
            List<String> permisos = jwtClaimsReader.obtenerPermisos(claims);
            Long idDonante = jwtClaimsReader.obtenerDonanteId(claims);
            Long idEntidad = jwtClaimsReader.obtenerEntidadId(claims);
            Long idRepartidor = jwtClaimsReader.obtenerRepartidorId(claims);

            request.getSession().setAttribute("rol", rol);
            request.getSession().setAttribute("permisos", permisos);

            request.getSession().setAttribute("idDonante", idDonante);
            request.getSession().setAttribute("idEntidadBeneficiaria", idEntidad);
            request.getSession().setAttribute("idRepartidor", idRepartidor);

            // 4. Mapear autoridades para Spring Security del Frontend
            List<GrantedAuthority> authorities = new ArrayList<>();
            if (rol != null && !rol.isBlank()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
            }
            if (permisos != null) {
                permisos.forEach(permiso -> authorities.add(new SimpleGrantedAuthority(permiso)));
            }

            return new UsernamePasswordAuthenticationToken(username, password, authorities);

        } catch (Exception e) {
            log.error("Error al autenticar contra el backend: {}", e.getMessage());
            throw new BadCredentialsException("Credenciales inválidas o servicio de autenticación no disponible");
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
