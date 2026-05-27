package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import java.time.LocalDate;
import java.util.List;

public record SolicitudResponse(
    Long id,
    String tipoSolicitud,
    String plazo,
    List<Long> necesidades,
    LocalDate fechaRegistro
) {}
