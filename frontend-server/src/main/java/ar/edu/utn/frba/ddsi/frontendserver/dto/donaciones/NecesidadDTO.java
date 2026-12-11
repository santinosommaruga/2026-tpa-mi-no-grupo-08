package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.time.LocalDate;

@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadDTO(
    Long idNecesidad,
    String descripcion,
    int cantidad,
    Double cantidadCubierta,
    String unidad,
    String estado,
    LocalDate fechaRegistro,
    SolicitudNecesidadDTO solicitudResponse,
    SubcategoriaDTO subcategoriaResponse
) {}