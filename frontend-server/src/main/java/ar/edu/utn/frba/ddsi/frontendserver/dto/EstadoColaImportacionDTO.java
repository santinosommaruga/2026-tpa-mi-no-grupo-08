package ar.edu.utn.frba.ddsi.frontendserver.dto;

import java.util.List;

public record EstadoColaImportacionDTO(
        ImportacionTareaDTO tareaActiva,
        List<ImportacionTareaDTO> tareasEncoladas,
        List<ImportacionTareaDTO> historialCompletadas
) {}
