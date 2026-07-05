package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.TipoBienData;

import java.time.LocalDate;

public record BienResponse(
    Long id,
    String descripcion,
    String path_foto,
    CategoriaResponse categoria,
    SubcategoriaResponse subcategoria,
    TipoBienData tipoBien,
    LocalDate fechaVencimiento,
    Boolean usado
) {}
