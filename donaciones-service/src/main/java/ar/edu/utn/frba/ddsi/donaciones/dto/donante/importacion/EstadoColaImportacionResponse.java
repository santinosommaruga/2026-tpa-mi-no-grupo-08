package ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion;

import java.util.List;

public record EstadoColaImportacionResponse(
        ImportacionTareaDTO tareaActiva,
        List<ImportacionTareaDTO> tareasEncoladas,
        List<ImportacionTareaDTO> historialCompletadas
) {}