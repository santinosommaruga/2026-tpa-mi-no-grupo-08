package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.time.LocalDateTime;

// Misión en curso de un donante (/incentivos-service/donantes/{id}/mision-actual).
// tipoMision: Racha | Completitud | DonacionesExitosas | HabilDonador · progreso: 0 a 100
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
