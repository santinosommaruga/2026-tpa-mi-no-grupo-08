package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

import java.util.List;

public record PropuestasDashboardResponse(
    List<DonacionPendienteAsignacionResponse> donacionesPendientes
) {}
