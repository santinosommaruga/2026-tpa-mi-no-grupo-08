package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo;

public record CambioPlazoSolicitudRequest(
        Long idSolicitud,
        String plazo
) {
}
