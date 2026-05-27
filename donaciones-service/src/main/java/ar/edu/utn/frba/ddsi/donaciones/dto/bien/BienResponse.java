package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import java.time.LocalDate;

public record BienResponse(
    Long id,
    String descripcion,
    String path_foto,
    Long idSubcategoria,
    String tipoBien,
    LocalDate fechaVencimiento,
    Boolean usado
) {}
