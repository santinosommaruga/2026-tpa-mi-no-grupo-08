package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioNotificacion;
import org.springframework.stereotype.Component;

@Component
public class NotificacionAdapterFactory {

  private final SendGridAdapter sendGridAdapter;
  private final TwilioWhatsAppAdapter twilioWhatsAppAdapter;
  private final SMSSimuladoAdapter smsSimuladoAdapter;

  public NotificacionAdapterFactory(SendGridAdapter sendGridAdapter,
                                    TwilioWhatsAppAdapter twilioWhatsAppAdapter,
                                    SMSSimuladoAdapter smsSimuladoAdapter) {
    this.sendGridAdapter = sendGridAdapter;
    this.twilioWhatsAppAdapter = twilioWhatsAppAdapter;
    this.smsSimuladoAdapter = smsSimuladoAdapter;
  }

  public NotificacionAdapter create(MedioNotificacion medio) {
    return switch (medio) {
      case EMAIL -> sendGridAdapter;
      case WHATSAPP -> twilioWhatsAppAdapter;
      case SMS -> smsSimuladoAdapter;
    };
  }
}