package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.util.List;

public record PropuestasDashboardResponseDTO(
    List<DonacionPendienteAsignacionDTO> donacionesPendientes,
    long totalDonacionesPendientes,
    int pagina,
    int tamanio,
    int totalPaginas
) {
  /** Respuesta sin paginar (todas las pendientes en una sola página). */
  public PropuestasDashboardResponseDTO(List<DonacionPendienteAsignacionDTO> donacionesPendientes) {
    this(donacionesPendientes,
        donacionesPendientes == null ? 0 : donacionesPendientes.size(),
        0,
        donacionesPendientes == null ? 0 : donacionesPendientes.size(),
        donacionesPendientes == null || donacionesPendientes.isEmpty() ? 0 : 1);
  }
}
