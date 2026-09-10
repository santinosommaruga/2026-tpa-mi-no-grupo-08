package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionSegmentadaResponse;

import java.time.LocalDate;
import java.util.List;

public record DonacionSegmentadaResponse(
    Long idDonacionSegmentada,
    Long idDonacion,
    Long idDonante,
    Long idBien,
    int cantidad,
    String unidad,
    String estado,
    LocalDate fechaRegistro,
    List<EstadoDonacionSegmentadaResponse> historialEstados,
    List<EstadoEntregaDonacionSegmentadaResponse> historialEntregas
) {}
