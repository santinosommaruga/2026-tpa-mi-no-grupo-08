package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.time.LocalDate;
import java.util.List;

public record DonacionSegmentadaDTO(
    Long idDonacionSegmentada,
    Long idDonacion,
    Long idDonante,
    Long idSubcategoria,
    List<ItemDonacionDTO> itemsADonar,
    Double cantidad,
    String unidad,
    Double peso,
    String estado,
    LocalDate fechaRegistro
) {}