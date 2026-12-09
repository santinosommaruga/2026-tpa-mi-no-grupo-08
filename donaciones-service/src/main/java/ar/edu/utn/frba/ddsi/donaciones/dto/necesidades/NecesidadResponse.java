package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades;


import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;

import java.time.LocalDate;

public record NecesidadResponse(
        Long idNecesidad,
        SubcategoriaResponse subcategoriaResponse,
        SolicitudResponse solicitudResponse,
        LocalDate fechaRegistro,
        String descripcion,
        int cantidad,
        Double cantidadCubierta,
        String unidad,
        String estado,
        HistorialEstadoNecesidadResponse historialEstados

){}
