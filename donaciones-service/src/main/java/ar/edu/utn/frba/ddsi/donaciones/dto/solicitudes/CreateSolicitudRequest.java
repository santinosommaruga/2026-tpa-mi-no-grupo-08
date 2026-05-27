package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import java.time.LocalDate;
import java.util.List;

public record CreateSolicitudRequest(
    Long id,
    List<Long> necesidades,
    String tipoSolicitud,
    LocalDate fechaRegistro,
    String plazo
){}
