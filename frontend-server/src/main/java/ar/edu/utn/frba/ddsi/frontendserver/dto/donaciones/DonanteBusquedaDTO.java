package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteBusquedaDTO(
        Long idDonante,
        String nombreORazonSocial,
        Long numeroDocumentoOCuil
) {}
