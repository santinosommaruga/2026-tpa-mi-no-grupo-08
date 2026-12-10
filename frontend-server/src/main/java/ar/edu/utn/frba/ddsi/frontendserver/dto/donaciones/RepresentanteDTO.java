package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RepresentanteDTO(
        Long idRepresentante,
        Long idRepresentado,
        String tipoRepresentado,
        String tipoContactoPreferido,
        String nombre,
        String telefono,
        String mail,
        String whatsapp
) {}
