package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.time.LocalDate;

public record ItemDonacionDTO(
    Long idItemDonacion,
    Long idBien,
    String descripcionBien,
    Double cantidad,
    Boolean usado,
    LocalDate fechaVencimiento,
    String path_foto
) {}
