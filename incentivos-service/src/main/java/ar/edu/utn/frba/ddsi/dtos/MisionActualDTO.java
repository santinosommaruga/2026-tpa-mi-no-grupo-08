package ar.edu.utn.frba.ddsi.dtos;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.TipoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;

import java.time.LocalDateTime;

public record MisionActualDTO(
        Long idMision,
        String tipoMision,
        TipoCategoria categoria,
        EstadoMision estado,
        Integer progreso,
        Integer distanciaAObjetivo,
        LocalDateTime fechaIniciada
) {
}
