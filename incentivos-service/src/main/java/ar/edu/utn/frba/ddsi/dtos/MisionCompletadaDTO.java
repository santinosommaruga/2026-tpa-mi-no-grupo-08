package ar.edu.utn.frba.ddsi.dtos;


import java.time.LocalDateTime;

public record MisionCompletadaDTO(
        Long id,
        InsigniaDTO insignia,
        LocalDateTime fechaIniciada,
        LocalDateTime fechaCompletada
) {
}
