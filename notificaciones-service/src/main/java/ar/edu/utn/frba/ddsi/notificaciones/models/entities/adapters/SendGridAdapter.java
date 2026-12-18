package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoNotificacion;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.ClickTrackingSetting;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.TrackingSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.text.Normalizer;
import java.util.Locale;

@Component
public class SendGridAdapter implements NotificacionAdapter {

  @Value("${sendgrid.api.key}")
  private String apiKey;

  @Value("${sendgrid.from.email}")
  private String fromEmail;

  @Override
  public void enviar(Notificacion notificacion) {
    Email from = new Email(fromEmail, "DonaTrack");
    Email to = new Email(notificacion.getDestinatario());

    // Va en dos versiones: texto plano (para los programas que no muestran HTML) y HTML.
    // SendGrid pide que la de texto plano vaya primero.
    Content texto = new Content("text/plain", notificacion.getMensaje());
    Mail mail = new Mail(from, asunto(notificacion), to, texto);
    mail.addContent(new Content("text/html", html(notificacion.getMensaje())));

    // Sin seguimiento de clics: SendGrid no reemplaza los links por los suyos y llegan tal cual
    ClickTrackingSetting sinSeguimiento = new ClickTrackingSetting();
    sinSeguimiento.setEnable(false);
    sinSeguimiento.setEnableText(false);
    TrackingSettings tracking = new TrackingSettings();
    tracking.setClickTrackingSetting(sinSeguimiento);
    mail.setTrackingSettings(tracking);

    SendGrid sg = new SendGrid(apiKey);
    Request request = new Request();
    try {
      request.setMethod(Method.POST);
      request.setEndpoint("mail/send");
      request.setBody(mail.build());
      Response response = sg.api(request);
      if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
        notificacion.marcarComoEnviada();
      } else {
        notificacion.marcarComoFallida("Error HTTP: " + response.getStatusCode());
        System.err.println("Error enviando email: " + response.getStatusCode());
      }
    } catch (IOException e) {
      notificacion.marcarComoFallida("IOException: " + e.getMessage());
      System.err.println("Error enviando email: " + e.getMessage());
    }
  }

  // Cada aviso con su propio asunto. Logística, incentivos y las credenciales mandan casi todo como
  // GENERICO: si todos salieran como "Novedades de DonaTrack", Gmail los junta en una sola conversación
  // y los filtros los tratan como un envío masivo. Para esos, el asunto sale de qué dice el mensaje
  private String asunto(Notificacion notificacion) {
    TipoNotificacion tipo = notificacion.getTipo();
    if (tipo != null && tipo != TipoNotificacion.GENERICO) {
      return switch (tipo) {
        case BIENVENIDA -> "Te damos la bienvenida a DonaTrack";
        case DONACION_RECIBIDA -> "Tu donación fue recibida";
        case MISION_COMPLETADA -> "¡Completaste una misión en DonaTrack!";
        case RECORDATORIO -> "Recordatorio de DonaTrack";
        case GENERICO -> "Novedades de DonaTrack";
      };
    }
    String texto = sinTildes(notificacion.getMensaje());
    if (texto.contains("no pudo concretarse")) return "Una entrega no pudo concretarse";
    if (texto.contains("entregada exitosamente")) return "Tu donación fue entregada";
    if (texto.contains("en camino")) return "Tu donación está en camino";
    if (texto.contains("subiste de categoria")) return "¡Subiste de categoría en DonaTrack!";
    if (texto.contains("mision")) return "¡Completaste una misión en DonaTrack!";
    if (texto.contains("contrasena") || texto.contains("bienvenida")) return "Tu cuenta en DonaTrack";
    if (texto.contains("asignad")) return "Novedades de tu donación";
    return "Novedades de DonaTrack";
  }

  private static String sinTildes(String texto) {
    if (texto == null) return "";
    return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
  }

  // Arma el HTML a partir del texto: escapa los caracteres especiales (para que nadie pueda meter
  // HTML propio en el mensaje), convierte los links en links clickeables y los saltos de línea en <br>
  private String html(String mensaje) {
    String cuerpo = HtmlUtils.htmlEscape(mensaje == null ? "" : mensaje)
            .replaceAll("(https?://[^\\s<]+[^\\s<.,;:!?)])", "<a href=\"$1\" style=\"color:#e11d48\">$1</a>")
            .replace("\n", "<br>");
    return """
        <div style="background:#f6f4f1;padding:24px;font-family:Arial,Helvetica,sans-serif">
          <div style="max-width:560px;margin:0 auto;background:#ffffff;border-radius:12px;overflow:hidden">
            <div style="background:#e11d48;color:#ffffff;padding:16px 24px;font-size:20px;font-weight:bold">
              DonaTrack
            </div>
            <div style="padding:24px;color:#1f2937;font-size:15px;line-height:1.6">
              %s
            </div>
            <div style="padding:12px 24px;color:#6b7280;font-size:12px;border-top:1px solid #eeeeee">
              Este mail lo envió DonaTrack automáticamente. No hace falta que lo respondas.
            </div>
          </div>
        </div>
        """.formatted(cuerpo);
  }
}