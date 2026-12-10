package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ColeccionDonacionesSegmentadasDTO(
    @JsonProperty("donaciones")
    List<DonacionSegmentadaDTO> donacionesSegmentadas
) {}