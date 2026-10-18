package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.util.List;

public record EntidadBeneficiariaDTO(
    Long idEntidadBeneficiaria,
    String razonSocial,
    String direccion,
    String telefono,
    Double latitud,
    Double longitud,
    List<RepresentanteDTO> representantes
) {}