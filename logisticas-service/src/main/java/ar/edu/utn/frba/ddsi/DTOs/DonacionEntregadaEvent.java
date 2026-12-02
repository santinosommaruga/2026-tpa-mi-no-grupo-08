package ar.edu.utn.frba.ddsi.DTOs;

import java.time.LocalDateTime;

// Se publica por RabbitMQ cuando la entidad confirma una entrega; lo consume incentivos para el progreso del donante
public record DonacionEntregadaEvent(
    Long idDonante,
    Long idDonacion,
    Long idEntidadBeneficiaria,
    LocalDateTime fecha
) {
}
