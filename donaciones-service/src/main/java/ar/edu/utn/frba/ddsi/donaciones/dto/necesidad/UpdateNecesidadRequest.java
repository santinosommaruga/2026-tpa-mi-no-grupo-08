package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

public record UpdateNecesidadRequest (
        Long idBien,
        int cantidad,
        String unidad
){}
