package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntidadBeneficiariaDTO(
        Long idEntidadBeneficiaria,
        String razonSocial,
        String direccion,
        String telefono,
        Double latitud,
        Double longitud,
        List<RepresentanteDTO> representantes
) {}
