package ar.edu.utn.frba.ddsi.frontendserver.dto;

public record LandingMetricsDTO(
        Long donacionesEntregadas,
        Long entidadesBeneficiarias,
        Long donantesActivos,
        Long donacionesEsteMes
) {}