package ar.edu.utn.frba.ddsi.donaciones.dto.metrics;

public record LandingMetricsDTO(
        Long donacionesEntregadas,
        Long entidadesBeneficiarias,
        Long donantesActivos,
        Long donacionesEsteMes
) {}