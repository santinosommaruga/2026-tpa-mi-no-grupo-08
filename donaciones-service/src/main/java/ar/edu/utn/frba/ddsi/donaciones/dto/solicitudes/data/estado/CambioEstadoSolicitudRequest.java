package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado;

public record CambioEstadoSolicitudRequest(
        Long idSolicitud,
        String estado,
        String descripcionEstado
) {
}
