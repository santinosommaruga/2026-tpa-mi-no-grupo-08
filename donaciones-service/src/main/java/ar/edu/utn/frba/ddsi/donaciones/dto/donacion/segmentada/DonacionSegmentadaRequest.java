package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

public record DonacionSegmentadaRequest (
    Long idDonacionSegmentada,
    Long idBien,
    Long idSubcategoria,
    Long idDonacion,
    Long idDonante,
    String unidad,
    Float cantidad,
    Double peso, // kg
    DimensionesDTO dimensiones
){}
