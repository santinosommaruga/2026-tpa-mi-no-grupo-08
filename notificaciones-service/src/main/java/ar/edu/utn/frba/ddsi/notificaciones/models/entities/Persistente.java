package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.LocalDateTime;

@MappedSuperclass
@Getter
public abstract class Persistente {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private LocalDateTime fechaAlta;

  public Persistente() {
    this.fechaAlta = LocalDateTime.now();
  }
}