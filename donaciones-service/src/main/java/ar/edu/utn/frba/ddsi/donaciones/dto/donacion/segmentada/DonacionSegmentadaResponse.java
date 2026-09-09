package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionResponse;

import java.util.List;

public record DonacionSegmentadaResponse(
    Long idDonacionSegmentada,
    Long idDonacion,
    Long idDonante,
    Long idBien,
    int cantidad,
    String unidad,
    String estado,
    List<EstadoDonacionResponse> historialEstados,
    List<EstadoEntregaDonacionResponse> historialEntregas
) {}
