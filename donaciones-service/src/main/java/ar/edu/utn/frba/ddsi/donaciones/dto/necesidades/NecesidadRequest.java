package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;

import java.time.LocalDate;

public record NecesidadRequest(
        Long idNecesidad,
        SolicitudRequest solicitudRequest,
        SubcategoriaRequest subcategoriaRequest,
        String descripcion,
        int cantidad,
        String unidad
)
{}
