package ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados;

public record CambioEstadoNecesidadRequest(
        Long idNecesidad,
        String estado,
        String descripcionEstado
) {
}
