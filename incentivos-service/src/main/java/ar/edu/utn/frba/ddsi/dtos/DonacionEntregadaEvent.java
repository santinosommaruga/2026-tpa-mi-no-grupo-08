package ar.edu.utn.frba.ddsi.dtos;

import java.time.LocalDateTime;

// Lo publica logística por RabbitMQ cuando la entidad confirma una entrega
public record DonacionEntregadaEvent(
    Long idDonante,
    Long idDonacion,
    Long idEntidadBeneficiaria,
    LocalDateTime fecha
) {
}
