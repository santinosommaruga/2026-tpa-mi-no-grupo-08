package ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion;

public record ImportacionTareaDTO(
        String id,
        String nombreArchivo,
        Long filasProcesadas,
        Long totalFilas,
        Integer porcentaje,
        String estado,
        String fechaCreacion
) {}
