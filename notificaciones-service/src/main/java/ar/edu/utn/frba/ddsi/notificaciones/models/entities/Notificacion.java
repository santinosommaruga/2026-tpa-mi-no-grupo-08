package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "notificacion")
public class Notificacion extends Persistente {

  @Column
  @Enumerated(EnumType.STRING)
  private MedioNotificacion medio;

  @Column
  @Enumerated(EnumType.STRING)
  private TipoNotificacion tipo;

  @Column
  private String destinatario;

  @Column(columnDefinition = "TEXT")
  private String mensaje;

  @Column
  @Enumerated(EnumType.STRING)
  private EstadoNotificacion estado;

  @Column
  private LocalDateTime fechaEnviado;

  @OneToMany(mappedBy = "notificacion", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<EventoNotificacion> historial = new ArrayList<>();

  public Notificacion(MedioNotificacion medio, TipoNotificacion tipo, String destinatario, String mensaje) {
    this.medio = medio;
    this.tipo = tipo;
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.estado = EstadoNotificacion.PENDIENTE;
    this.historial.add(new EventoNotificacion(EstadoNotificacion.PENDIENTE, "Notificación creada", this));
  }

  public Notificacion() {}

  public void marcarComoEnProceso() {
    this.estado = EstadoNotificacion.EN_PROCESO;
    this.historial.add(new EventoNotificacion(EstadoNotificacion.EN_PROCESO, "Iniciando envío", this));
  }

  public void marcarComoEnviada() {
    this.estado = EstadoNotificacion.ENVIADA;
    this.fechaEnviado = LocalDateTime.now();
    this.historial.add(new EventoNotificacion(EstadoNotificacion.ENVIADA, "Enviada exitosamente", this));
  }

  public void marcarComoFallida(String motivo) {
    this.estado = EstadoNotificacion.FALLIDA;
    this.historial.add(new EventoNotificacion(EstadoNotificacion.FALLIDA, motivo, this));
  }

  public void marcarComoFallida() {
    marcarComoFallida("Error desconocido");
  }
}