package ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien;

import java.time.LocalDate;

// Se me hizo imposible pensar otra alternativa a hacer un record intermedio
// para saber cual es la data del tipo de bien
public record TipoBienData(
        String tipoBien,
        LocalDate fechaVencimiento,
        Boolean usado
) {}
