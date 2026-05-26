package ar.edu.utn.frba.ddsi.donaciones.dto.representante;

import java.util.List;

public record UpdateRepresentantesToDonanteEntidadRequest
(
    List<Long> representantes
) {}
