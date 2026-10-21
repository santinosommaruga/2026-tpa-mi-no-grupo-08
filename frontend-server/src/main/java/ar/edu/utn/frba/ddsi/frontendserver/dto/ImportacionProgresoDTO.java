package ar.edu.utn.frba.ddsi.frontendserver.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ImportacionProgresoDTO(
        String path,
        @JsonProperty("filasProcesadas") Long filasProcesadas,
        @JsonProperty("totalFilas") Long totalFilas,
        Integer porcentaje,
        String estado
) {}