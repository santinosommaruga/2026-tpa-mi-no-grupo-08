package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import lombok.Data;

public record DonacionSegmentadaRequest (
    Long idDonacionSegmentada,
    Long idBien,
    Long idSubcategoria,
    Long idDonacion,
    Long idDonante,
    String estado,
    String unidad,
    int cantidad
){}
