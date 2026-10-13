package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;


import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionResponse;

import java.time.LocalDate;
import java.util.List;

public record DonacionResponse(
        Long idDonacion,
        Long idDonante,
        String descripcion,
        LocalDate fechaRegistro,
        List<ItemDonacionResponse> itemsADonar
) {}
