package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public record CambioEstadoDonacionSegmentadaRequestDTO(
    Long idDonacionSegmentada,
    String estado,
    String descripcionEstado
) {}
