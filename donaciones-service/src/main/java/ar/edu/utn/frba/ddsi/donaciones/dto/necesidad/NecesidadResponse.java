package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;


import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;

import java.util.List;

public record NecesidadResponse(
        Long idNecesidad,
        SubcategoriaResponse subcategoria,
        SolicitudResponse solicitud,
        int cantidad,
        String unidad,
        String estado,
        List<HistorialEstadoNecesidadResponse> historialEstados

){}
