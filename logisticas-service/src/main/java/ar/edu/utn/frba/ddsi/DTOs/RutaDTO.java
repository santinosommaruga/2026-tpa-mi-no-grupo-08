package ar.edu.utn.frba.ddsi.DTOs;

import ar.edu.utn.frba.ddsi.models.entities.Ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Parada;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Posicion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record RutaDTO(
        String id,
        String patenteCamion,
        LocalDate fecha,
        EstadoRuta estado,
        String origen,
        List<Parada> paradas,
        Posicion posicionActual,
        LocalDateTime ultimaActualizacion
) {
}
