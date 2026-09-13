package ar.edu.utn.frba.ddsi.donaciones.dto.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaResponse;

import java.time.LocalDate;

public record BienResponse(
    Long idBien,
    SubcategoriaResponse subcategoriaResponse,
    String descripcion,
    String path_foto,
    String tipoBien,
    LocalDate fechaVencimiento,
    Boolean usado
) {}
