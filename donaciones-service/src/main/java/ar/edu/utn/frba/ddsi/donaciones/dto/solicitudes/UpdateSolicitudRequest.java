package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import java.time.LocalDate;
import java.util.List;

public record UpdateSolicitudRequest(
    List<Long> necesidades,
    String tipoSolicitud,
    String plazo
){}
