package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item;

import java.time.LocalDate;

public record ItemDonacionRequest(
        Long idItemDonacion,
        Long idBien,
        Integer cantidad,
        Boolean usado,
        LocalDate fechaVencimiento,
        String path_foto
) {}
