package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaCruce;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import java.util.List;

public interface AlgoritmoMatchmaking {

  List<PropuestaCruce> generarRanking(List<Necesidad> necesidades, DonacionSegmentada donacion);
}
