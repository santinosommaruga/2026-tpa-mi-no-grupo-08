package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionRequest;

import java.util.List;

public record DonacionRequest(
        Long idDonacion,
        Long idDonante,
        String descripcion,
        List<ItemDonacionRequest> itemsADonar
) {}
