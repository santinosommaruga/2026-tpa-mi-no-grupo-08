package ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria;


import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentanteRequest;

import java.util.List;

public record EntidadBeneficiariaRequest
(
    Long idEntidadBeneficiaria,
    String razonSocial,
    String direccion,
    String telefono,
    Double latitud,
    Double longitud,
    List<RepresentanteRequest> representantes
) {}
