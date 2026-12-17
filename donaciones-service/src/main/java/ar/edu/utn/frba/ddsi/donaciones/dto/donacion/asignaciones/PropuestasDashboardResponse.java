package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

import java.util.List;

/**
 * Donaciones pendientes de asignación con sus propuestas. Cuando se pide por páginas, los datos de
 * paginación indican cuántas donaciones pendientes hay en total y qué página se está devolviendo.
 */
public record PropuestasDashboardResponse(
    List<DonacionPendienteAsignacionResponse> donacionesPendientes,
    long totalDonacionesPendientes,
    int pagina,
    int tamanio,
    int totalPaginas
) {
  /** Respuesta sin paginar: trae todas las pendientes en una sola página. */
  public PropuestasDashboardResponse(List<DonacionPendienteAsignacionResponse> donacionesPendientes) {
    this(donacionesPendientes,
        donacionesPendientes == null ? 0 : donacionesPendientes.size(),
        0,
        donacionesPendientes == null ? 0 : donacionesPendientes.size(),
        donacionesPendientes == null || donacionesPendientes.isEmpty() ? 0 : 1);
  }
}