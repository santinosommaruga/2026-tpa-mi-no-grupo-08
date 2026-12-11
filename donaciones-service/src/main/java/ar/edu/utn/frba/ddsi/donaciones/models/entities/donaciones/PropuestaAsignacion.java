package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "propuesta_asignacion")
public class PropuestaAsignacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "DonacionSegmentada_ID")
  DonacionSegmentada donacion;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Necesidad_ID")
  Necesidad necesidad;

  @Column(name = "score")
  double score;

  @Column(name = "nombre_algoritmo")
  String nombreAlgoritmo;

  @Column
  boolean coincideConTodos;

  @Column
  boolean asignada;

  @Column
  boolean vigente;

  @Column(name = "fecha_creacion")
  LocalDate fechaDeCreacion;

  public void marcarComoAsignada(){
    this.asignada = true;
  }

  public void marcarComoNoVigente(){
    this.vigente = false;
  }
}
