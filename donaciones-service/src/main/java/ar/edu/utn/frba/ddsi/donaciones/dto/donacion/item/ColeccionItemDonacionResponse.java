package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item;

import java.util.List;

public record ColeccionItemDonacionResponse(
        List<ItemDonacionResponse> items
) {}
