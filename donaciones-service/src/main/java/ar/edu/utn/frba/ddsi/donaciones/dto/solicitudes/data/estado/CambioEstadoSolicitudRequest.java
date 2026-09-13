package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado;

public record CambioEstadoSolicitudRequest(
        String estado,
        String descripcionEstado
) {
}
