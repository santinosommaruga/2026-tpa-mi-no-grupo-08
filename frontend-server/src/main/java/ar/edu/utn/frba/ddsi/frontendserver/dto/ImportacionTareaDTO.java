package ar.edu.utn.frba.ddsi.frontendserver.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ImportacionTareaDTO(
        String id,
        String nombreArchivo,
        @JsonProperty("filasProcesadas") Long filasProcesadas,
        @JsonProperty("totalFilas") Long totalFilas,
        Integer porcentaje,
        String estado,
        String fechaCreacion
) {}