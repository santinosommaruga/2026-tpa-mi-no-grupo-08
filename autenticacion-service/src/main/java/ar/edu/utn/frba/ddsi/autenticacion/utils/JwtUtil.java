package ar.edu.utn.frba.ddsi.autenticacion.utils;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

  public static final String CLAIM_ROL = "rol";
  public static final String CLAIM_PERMISOS = "permisos";
  public static final String CLAIM_TYPE = "type";
  public static final String TYPE_REFRESH = "refresh";
  public static final String CLAIM_DONANTE_ID = "idDonante";
  public static final String CLAIM_ENTIDAD_ID = "idEntidadBeneficiaria";
  public static final String CLAIM_REPARTIDOR_ID = "idRepartidor";
  public static final String CLAIM_ADMIN_ID = "idAdmin";

  private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000;
  private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000;

  private final Key key;

  public JwtUtil(@Value("${jwt.secret:EstaEsUnaClaveSecretaMuyLargaYSeguraParaFirmarLosTokensJWT123456}") String secret) {
    String claveSegura = "EstaEsUnaClaveSecretaMuyLargaYSeguraParaFirmarLosTokensJWT123456";
    if (secret != null && !secret.trim().isEmpty() && secret.getBytes(StandardCharsets.UTF_8).length >= 32) {
      claveSegura = secret.trim();
    }
    this.key = Keys.hmacShaKeyFor(claveSegura.getBytes(StandardCharsets.UTF_8));
  }

  public String generarAccessToken(Usuario usuario) {
    List<String> permisos = (usuario.getRol() != null && usuario.getRol().getPermisos() != null)
            ? usuario.getRol().getPermisos().stream()
              .map(Permiso::getNombre)
              .collect(Collectors.toList())
            : List.of();

    String rolNombre = (usuario.getRol() != null) ? usuario.getRol().getNombre() : "";

    return Jwts.builder()
            .setSubject(usuario.getMail())
            .setIssuer("donatrack-auth")
            .claim(CLAIM_ROL, rolNombre)
            .claim(CLAIM_PERMISOS, permisos)
            .claim(CLAIM_DONANTE_ID, usuario.getDonanteId())
            .claim(CLAIM_ENTIDAD_ID, usuario.getEntidadId())
            .claim(CLAIM_REPARTIDOR_ID, usuario.getRepartidorId())
            .claim(CLAIM_ADMIN_ID, usuario.getAdminId())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
  }

  public String generarRefreshToken(String username) {
    return Jwts.builder()
            .setSubject(username)
            .setIssuer("donatrack-auth")
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
            .claim(CLAIM_TYPE, TYPE_REFRESH)
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
  }

  public Claims parsearClaims(String token) {
    return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody();
  }
}
