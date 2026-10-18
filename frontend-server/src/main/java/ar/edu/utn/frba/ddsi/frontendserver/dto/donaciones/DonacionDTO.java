package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.time.LocalDate;
import java.util.List;

public record DonacionDTO(
    Long idDonacion,
    Long idDonante,
    String descripcion,
    LocalDate fechaRegistro,
    List<ItemDonacionDTO> itemsADonar
) {}