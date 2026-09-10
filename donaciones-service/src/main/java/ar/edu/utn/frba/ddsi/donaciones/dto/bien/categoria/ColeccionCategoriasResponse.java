package ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria;

import java.time.LocalDate;
import java.util.List;

public record ColeccionCategoriasResponse(
        List<CategoriaResponse> categorias
) {
}
