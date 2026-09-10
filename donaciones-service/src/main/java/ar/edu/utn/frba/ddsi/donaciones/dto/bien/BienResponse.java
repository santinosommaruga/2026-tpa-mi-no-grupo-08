package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienResponse;

public record BienResponse(
    Long idBien,
    String descripcion,
    String path_foto,
    SubcategoriaResponse subcategoria,
    BienesSegunTipoBienResponse tipoBien
) {}
