package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.EstadoSolicitud;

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
