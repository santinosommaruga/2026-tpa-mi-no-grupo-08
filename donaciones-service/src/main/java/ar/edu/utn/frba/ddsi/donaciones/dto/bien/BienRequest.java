package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienRequest;

public record BienRequest(
    Long idBien,
    String descripcion,
    String path_foto,
    SubcategoriaRequest subcategoria,
    BienesSegunTipoBienRequest tipoBien
) {}
