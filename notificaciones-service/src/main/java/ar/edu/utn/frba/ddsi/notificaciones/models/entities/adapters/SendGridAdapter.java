package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SendGridAdapter implements NotificacionAdapter {

  @Value("${sendgrid.api.key}")
  private String apiKey;

  @Value("${sendgrid.from.email}")
  private String fromEmail;

  @Override
  public void enviar(Notificacion notificacion) {
    Email from = new Email(fromEmail);
    Email to = new Email(notificacion.getDestinatario());
    Content content = new Content("text/plain", notificacion.getMensaje());
    Mail mail = new Mail(from, "Notificación DonaTrack", to, content);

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
}