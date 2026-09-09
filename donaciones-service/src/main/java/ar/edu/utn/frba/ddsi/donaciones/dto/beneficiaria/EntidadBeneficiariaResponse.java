package ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;

import java.util.List;

public record EntidadBeneficiariaResponse
(
    Long idEntidadBeneficiaria,
    String razonSocial,
    String direccion,
    String telefono,
    List<RepresentanteResponse> representantes
) {}
