package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
// TODO: Falta persistirlo.
@AllArgsConstructor
@Data
public class PropuestaAsignacion {
  Long id;
  DonacionSegmentada donacion;
  Necesidad necesidad;
  double score;
  String nombreAlgoritmo;
  boolean coincideConTodos;
  boolean asignada;
  LocalDate fechaDeCreacion;

  public void marcarComoAsignada(){
    this.asignada = true;
  }
}
