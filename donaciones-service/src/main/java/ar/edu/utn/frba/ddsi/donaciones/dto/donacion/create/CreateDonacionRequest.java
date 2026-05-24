package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create;

import java.time.LocalDateTime;
import java.util.List;

public record CreateDonacionRequest(
        Long id,
        Long idDonante,
        String descripcion,
        List<Long> idsItemDonacion,
        LocalDateTime fechaDonacion
) {}
