package ar.edu.utn.frba.ddsi.DTOs;

public record CambioEstadoDonacionRequest(
        Long idDonacionSegmentada,
        String estado,
        String descripcionEstado
) {
}
