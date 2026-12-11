package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.time.LocalDate;
import java.util.List;

public record ColeccionNecesidadesDTO(
    LocalDate fechaInicio,
    LocalDate fechaFin,
    List<NecesidadDTO> necesidades
) {}
