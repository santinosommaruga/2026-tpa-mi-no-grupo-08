package ar.edu.utn.frba.ddsi.DTOs;

import ar.edu.utn.frba.ddsi.models.entities.Ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Posicion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record HojaDeRutaDTO(
        String idRuta,
        String patenteCamion,
        Long idChofer,
        LocalDate fecha,
        EstadoRuta estado,
        String origen,
        Posicion posicionDeposito,
        Double distanciaTotalKm,
        Integer duracionTotalMins,
        String horaInicioEstimada,
        String horaFinEstimada,
        Posicion posicionActual,
        LocalDateTime ultimaActualizacion,
        List<ParadaHojaDeRutaDTO> paradas
) {
}