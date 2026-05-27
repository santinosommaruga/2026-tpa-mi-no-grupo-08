package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

public record CreateNecesidadRequest(
        Long id,
        Long idBien,
        int cantidad,
        String unidad
)
{}
