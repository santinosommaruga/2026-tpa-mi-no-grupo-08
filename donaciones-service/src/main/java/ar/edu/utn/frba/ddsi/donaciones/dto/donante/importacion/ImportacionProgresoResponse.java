package ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion;

public record ImportacionProgresoResponse(
        String path,
        Long filasProcesadas,
        Long totalFilas,
        Integer porcentaje,
        String estado
) {}
