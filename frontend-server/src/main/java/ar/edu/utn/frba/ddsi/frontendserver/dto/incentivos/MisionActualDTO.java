package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.time.LocalDateTime;

// Misión en curso del donante, progreso va de 0 a 100
public record MisionActualDTO(
        Long idMision,
        String tipoMision,
        String categoria,
        String estado,
        Integer progreso,
        Integer distanciaAObjetivo,
        LocalDateTime fechaIniciada
) {
}
