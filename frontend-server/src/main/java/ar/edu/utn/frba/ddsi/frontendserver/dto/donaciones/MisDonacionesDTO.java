package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MisDonacionesDTO(Long idDonante, List<MiDonacionDTO> donacionesSegmentadas) {}
