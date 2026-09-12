package ar.edu.utn.frba.ddsi.donaciones.dto.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;

import java.time.LocalDate;

public record BienRequest(
    Long idBien,
    SubcategoriaRequest subcategoriaRequest,
    String descripcion,
    String path_foto,
    String tipoBien,
    LocalDate fechaVencimiento,
    Boolean usado
) {}
