package ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria;


import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;

import java.util.List;

public record EntidadBeneficiariaRequest
(
    String razonSocial,
    String direccion,
    List<RepresentanteRequest> representantes,
    List<SolicitudRequest> solicitudes
) {}
