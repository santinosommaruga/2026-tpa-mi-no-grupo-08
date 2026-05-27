package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import java.time.LocalDate;

public record UpdateBienRequest(
    String descripcion,
    String path_foto,
    String subcategoria,
    String tipoBien,
    LocalDate fechaVencimiento,
    Boolean usado
) {}
