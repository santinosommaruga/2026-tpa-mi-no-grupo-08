package ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria;

import java.util.List;

public record CreateEntidadBeneficiariaRequest
(
    Long id,
    String razonSocial,
    String direccion,
    List<Long> representantes,
    List<Long> solicitudes
) {}
