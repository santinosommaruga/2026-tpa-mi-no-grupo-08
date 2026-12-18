package ar.edu.utn.frba.ddsi.frontendserver.dto.notificaciones;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Locale;

public record NotificacionDTO(
    Long id,
    String medio,
    String tipo,
    String destinatario,
    String mensaje,
    String estado,
    LocalDateTime fechaEnviado,
    LocalDateTime fechaAlta
) {
  // Categoría para los filtros de la pantalla: donaciones, misiones u otras.
  // Primero por el tipo; como logística, incentivos y las credenciales mandan casi todo como GENERICO,
  // si el tipo no alcanza se mira de qué habla el mensaje
  public String categoria() {
    if ("DONACION_RECIBIDA".equals(tipo)) return "donaciones";
    if ("MISION_COMPLETADA".equals(tipo)) return "misiones";
    String texto = sinTildes(mensaje);
    if (texto.contains("mision") || texto.contains("categoria") || texto.contains("insignia")) return "misiones";
    if (texto.contains("donacion") || texto.contains("entrega")) return "donaciones";
    return "otras";
  }

  private static String sinTildes(String texto) {
    if (texto == null) return "";
    return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
  }
}
