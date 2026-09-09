package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.historial.HistorialEstadoNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;

import java.util.List;

public record NecesidadRequest(
        Long idNecesidad,
        SubcategoriaRequest subcategoria,
        SolicitudRequest solicitud,
        int cantidad,
        String unidad,
        String estado,
        List<HistorialEstadoNecesidadRequest> historialEstados

)
{}
