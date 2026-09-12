package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados;

public record CambioEstadoDonacionSegmentadaRequest(
        Long idDonacionSegmentada,
        String estado,
        String descripcionEstado
) {
}
