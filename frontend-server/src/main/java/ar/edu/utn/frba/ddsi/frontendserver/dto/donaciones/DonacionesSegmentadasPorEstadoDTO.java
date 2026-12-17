package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionesSegmentadasPorEstadoDTO(
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<MiDonacionDTO> donacionesSegmentadas
) {}
