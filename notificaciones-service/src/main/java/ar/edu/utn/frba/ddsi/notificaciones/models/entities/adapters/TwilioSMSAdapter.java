package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TwilioSMSAdapter implements NotificacionAdapter {

  @Value("${twilio.account.sid}")
  private String accountSid;

  @Value("${twilio.auth.token}")
  private String authToken;

  @Value("${twilio.sms.from}")
  private String from;

  @Override
  public void enviar(Notificacion notificacion) {
    try {
      Twilio.init(accountSid, authToken);
      Message message = Message.creator(
          new PhoneNumber(notificacion.getDestinatario()),
          new PhoneNumber(from),
          notificacion.getMensaje()
      ).create();
      System.out.println("SMS enviado con SID: " + message.getSid());
      notificacion.marcarComoEnviada();
    } catch (Exception e) {
      notificacion.marcarComoFallida("Error Twilio SMS: " + e.getMessage());
    }
  }
}