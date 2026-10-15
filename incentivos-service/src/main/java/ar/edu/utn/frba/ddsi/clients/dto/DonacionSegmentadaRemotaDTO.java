package ar.edu.utn.frba.ddsi.clients.dto;

import java.time.LocalDate;
import java.util.List;

public record DonacionSegmentadaRemotaDTO(
        Long idDonacionSegmentada,
        Long idDonacion,
        Long idDonante,
        Long idSubcategoria,
        List<ItemDonacionRemotoDTO> itemsADonar,
        Double cantidad,
        String unidad,
        String estado,
        LocalDate fechaRegistro
) {}
