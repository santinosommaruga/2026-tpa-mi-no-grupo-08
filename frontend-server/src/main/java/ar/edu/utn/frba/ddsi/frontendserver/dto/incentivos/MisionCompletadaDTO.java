package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.time.LocalDateTime;

// Misión completada con su insignia
public record MisionCompletadaDTO(Long id, InsigniaDTO insignia, LocalDateTime fechaIniciada, LocalDateTime fechaCompletada) {
}
