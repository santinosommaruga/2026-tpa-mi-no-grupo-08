package ar.edu.utn.frba.ddsi.DTOs;

import java.time.LocalDateTime;

public record UbicacionRutaDTO(
        String rutaId,
        String patenteCamion,
        Double latitud,
        Double longitud,
        LocalDateTime ultimaActualizacion
) {
}
