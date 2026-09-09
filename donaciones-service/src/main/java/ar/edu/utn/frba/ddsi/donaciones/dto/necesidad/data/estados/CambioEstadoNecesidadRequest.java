package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados;

public record CambioEstadoNecesidadRequest(
        Long idNecesidad,
        String estado,
        String descripcionEstado
) {
}
