package ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentanteResponse;

import java.util.List;

public record EntidadBeneficiariaResponse
(
    Long idEntidadBeneficiaria,
    String razonSocial,
    String direccion,
    String telefono,
    Double latitud,
    Double longitud,
    List<RepresentanteResponse> representantes
) {}
