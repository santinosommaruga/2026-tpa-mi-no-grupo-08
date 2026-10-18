package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "template_notificacion")
public class TemplateNotificacion extends Persistente {

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, unique = true)
  private TipoNotificacion tipo;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String cuerpo;

  public TemplateNotificacion() {}

  public TemplateNotificacion(TipoNotificacion tipo, String cuerpo) {
    this.tipo = tipo;
    this.cuerpo = cuerpo;
  }

  public String aplicar(String destinatario, String mensaje) {
    return cuerpo
        .replace("{destinatario}", destinatario)
        .replace("{mensaje}", mensaje);
  }
}