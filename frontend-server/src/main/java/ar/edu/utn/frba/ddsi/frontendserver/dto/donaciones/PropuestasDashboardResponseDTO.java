package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.util.List;

public record PropuestasDashboardResponseDTO(
    List<DonacionPendienteAsignacionDTO> donacionesPendientes
) {}
