package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;

public record PropuestaCruce(
    DonacionSegmentada donacion,
    Necesidad necesidad,
    double score,
    String nombreAlgoritmo
){}
