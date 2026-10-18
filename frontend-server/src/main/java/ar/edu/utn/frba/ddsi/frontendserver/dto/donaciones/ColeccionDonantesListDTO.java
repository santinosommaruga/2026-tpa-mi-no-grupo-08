package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.time.LocalDate;
import java.util.List;

public record ColeccionDonantesListDTO(LocalDate fechaInicio, LocalDate fechaFin, List<DonanteDTO> donantes) {}
