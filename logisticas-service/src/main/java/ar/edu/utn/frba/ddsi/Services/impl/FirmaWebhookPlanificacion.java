package ar.edu.utn.frba.ddsi.Services.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

// Verifica el header X-Signature del webhook del planificador:
// "sha256=" + HMAC-SHA256(clientSecret, cuerpo crudo en UTF-8), comparado en tiempo constante
@Component
public class FirmaWebhookPlanificacion {
    private static final String PREFIJO = "sha256=";
    private final String clientSecret;

    public FirmaWebhookPlanificacion(@Value("${planificacion_client_secret:}") String clientSecret) {
        this.clientSecret = clientSecret;
    }

    // Sin clientSecret configurado (tests, entorno sin clave) no se exige firma
    public boolean exigeFirma() {
        return clientSecret != null && !clientSecret.isBlank();
    }

    public boolean esValida(byte[] cuerpo, String firmaRecibida) {
        if (!exigeFirma()) return true;
        if (firmaRecibida == null || !firmaRecibida.startsWith(PREFIJO)) return false;
        byte[] esperada = (PREFIJO + firmar(cuerpo)).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(esperada, firmaRecibida.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
    }

    private String firmar(byte[] cuerpo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(cuerpo));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular la firma del webhook", e);
        }
    }
}
