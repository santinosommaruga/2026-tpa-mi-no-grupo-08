package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.TipoBienData;

import java.time.LocalDate;
public record BienRequest(
    Long id,
    String descripcion,
    String path_foto,
    CategoriaRequest categoria,
    SubcategoriaRequest subcategoria,
    TipoBienData tipoBien,
    LocalDate fechaVencimiento,
    Boolean usado
) {}
