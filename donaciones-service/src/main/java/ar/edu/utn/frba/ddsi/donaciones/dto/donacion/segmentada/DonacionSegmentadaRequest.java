package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionRequest;

import java.util.List;

public record DonacionSegmentadaRequest(
        Long idDonacionSegmentada,
        List<ItemDonacionRequest> itemsADonar,
        Long idSubcategoria,
        Long idDonacion,
        Long idDonante,
        String unidad,
        Double cantidad,
        Double peso, // kg
        DimensionesDTO dimensiones
) {}
