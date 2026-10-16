package ar.edu.utn.frba.ddsi.frontendserver.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;

/**
 * Lee y verifica los claims del JWT generado por el backend (donaciones-service).
 * Permite extraer el rol (String) y los permisos (List<String>) sin realizar llamadas HTTP adicionales.
 */
@Component
public class JwtClaimsReader {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_PERMISOS = "permisos";

    private final Key key;

    public JwtClaimsReader(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims leerClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String obtenerRol(Claims claims) {
        Object rolObj = claims.get(CLAIM_ROL);
        return rolObj != null ? rolObj.toString() : null;
    }

    public Long obtenerDonanteId(Claims claims) {
        Object val = claims.get("idDonante");
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try { return Long.valueOf(val.toString()); } catch (NumberFormatException e) { return null; }
    }

    public Long obtenerEntidadId(Claims claims) {
        Object val = claims.get("idEntidadBeneficiaria");
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try { return Long.valueOf(val.toString()); } catch (NumberFormatException e) { return null; }
    }

    @SuppressWarnings("unchecked")
    public List<String> obtenerPermisos(Claims claims) {
        Object permisosObj = claims.get(CLAIM_PERMISOS);
        if (permisosObj instanceof List<?>) {
            return ((List<?>) permisosObj).stream()
                    .map(Object::toString)
                    .toList();
        }
        return List.of();
    }
}
