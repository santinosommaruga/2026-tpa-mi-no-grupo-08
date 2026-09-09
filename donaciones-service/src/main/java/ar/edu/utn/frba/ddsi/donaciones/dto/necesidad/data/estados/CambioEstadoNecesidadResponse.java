package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.necesidadXestado.EstadoNecesidadResponse;

import java.time.LocalDateTime;
import java.util.List;

public record CambioEstadoNecesidadResponse(
        Long idNecesidad,
        Long idSubcategoria,
        Long idSolicitud,
        String estado,
        String descripcion,
        LocalDateTime timestamp,
        List<EstadoNecesidadResponse> estados
)
{}
