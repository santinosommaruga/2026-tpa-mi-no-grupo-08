package ar.edu.utn.frba.ddsi.logisticas;

import ar.edu.utn.frba.ddsi.Services.impl.FirmaWebhookPlanificacion;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirmaWebhookPlanificacionTests {
    private static final String SECRETO = "secreto-de-prueba";
    private static final byte[] CUERPO = "{\"request_id\":\"abc\",\"event_type\":\"routing.completed\"}".getBytes(StandardCharsets.UTF_8);

    private static String firmar(String secreto, byte[] cuerpo) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return "sha256=" + HexFormat.of().formatHex(mac.doFinal(cuerpo));
    }

    @Test
    void aceptaLaFirmaCalculadaConElClientSecret() throws Exception {
        assertTrue(new FirmaWebhookPlanificacion(SECRETO).esValida(CUERPO, firmar(SECRETO, CUERPO)));
    }

    @Test
    void rechazaFirmaDeOtroSecretoOCuerpoAlterado() throws Exception {
        FirmaWebhookPlanificacion firma = new FirmaWebhookPlanificacion(SECRETO);
        assertFalse(firma.esValida(CUERPO, firmar("otro-secreto", CUERPO)));
        byte[] alterado = "{\"request_id\":\"xyz\"}".getBytes(StandardCharsets.UTF_8);
        assertFalse(firma.esValida(alterado, firmar(SECRETO, CUERPO)));
    }

    @Test
    void rechazaSinFirmaCuandoHaySecretoConfigurado() {
        FirmaWebhookPlanificacion firma = new FirmaWebhookPlanificacion(SECRETO);
        assertFalse(firma.esValida(CUERPO, null));
        assertFalse(firma.esValida(CUERPO, "abc123"));
    }

    @Test
    void sinSecretoConfiguradoNoExigeFirma() {
        assertTrue(new FirmaWebhookPlanificacion("").esValida(CUERPO, null));
    }
}
