package ar.edu.utn.frba.ddsi.frontendserver.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;

@Component
public class JwtClaimsReader {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_PERMISOS = "permisos";

    private final Key key;

    public JwtClaimsReader(@Value("${jwt.secret:EstaEsUnaClaveSecretaMuyLargaYSeguraParaFirmarLosTokensJWT123456}") String secret) {
        String claveSegura = "EstaEsUnaClaveSecretaMuyLargaYSeguraParaFirmarLosTokensJWT123456";
        if (secret != null && !secret.trim().isEmpty() && secret.getBytes(StandardCharsets.UTF_8).length >= 32) {
            claveSegura = secret.trim();
        }
        this.key = Keys.hmacShaKeyFor(claveSegura.getBytes(StandardCharsets.UTF_8));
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

    @SuppressWarnings("unchecked")
    public List<String> obtenerPermisos(Claims claims) {
        Object permisosObj = claims.get(CLAIM_PERMISOS);
        if (permisosObj instanceof List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        return List.of();
    }

    public Long obtenerDonanteId(Claims claims) {
        return parseLongClaim(claims, "idDonante");
    }

    public Long obtenerEntidadId(Claims claims) {
        return parseLongClaim(claims, "idEntidadBeneficiaria");
    }

    public Long obtenerRepartidorId(Claims claims) {
        return parseLongClaim(claims, "idRepartidor");
    }

    public Long obtenerAdminId(Claims claims) {
        return parseLongClaim(claims, "idAdmin");
    }

    private Long parseLongClaim(Claims claims, String keyName) {
        Object val = claims.get(keyName);
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.valueOf(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
