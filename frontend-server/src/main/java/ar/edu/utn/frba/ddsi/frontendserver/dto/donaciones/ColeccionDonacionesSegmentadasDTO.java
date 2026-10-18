package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.util.List;

public record ColeccionDonacionesSegmentadasDTO(
    List<DonacionSegmentadaDTO> donacionesSegmentadas
) {}