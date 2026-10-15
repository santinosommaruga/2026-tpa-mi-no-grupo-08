package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.HistorialEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.HistorialEstadoDonacionSegmentadaResponse;

import java.time.LocalDate;

public record DonacionSegmentadaResponse(
    Long idDonacionSegmentada,
    Long idDonacion,
    Long idDonante,
    Long idSubcategoria,
    Long idBien,
    Float cantidad,
    String unidad,
    Double peso,
    DimensionesDTO dimensiones,
    String estado,
    LocalDate fechaRegistro,
    HistorialEstadoDonacionSegmentadaResponse historialEstados,
    HistorialEstadoEntregaDonacionSegmentadaResponse historialEntregas
) {}
