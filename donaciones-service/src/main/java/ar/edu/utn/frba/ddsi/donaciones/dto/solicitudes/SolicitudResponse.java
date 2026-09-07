package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;

import java.time.LocalDate;
import java.util.List;

public record SolicitudResponse(
    Long id,
    Long idEntidadBeneficiaria,
    List<NecesidadResponse> necesidades,
    String estado,
    String tipoSolicitud,
    LocalDate fechaRegistro,
    String plazo
) {}
