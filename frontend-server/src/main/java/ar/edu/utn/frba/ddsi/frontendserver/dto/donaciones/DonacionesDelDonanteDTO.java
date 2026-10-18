package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.util.List;

public record DonacionesDelDonanteDTO(
    Long idDonante,
    List<DonacionDTO> donaciones
) {}