package ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria;


import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;

import java.util.List;

public record EntidadBeneficiariaRequest
(
    Long idEntidadBeneficiaria,
    String razonSocial,
    String direccion,
    String telefono,
    List<RepresentanteRequest> representantes
) {}
