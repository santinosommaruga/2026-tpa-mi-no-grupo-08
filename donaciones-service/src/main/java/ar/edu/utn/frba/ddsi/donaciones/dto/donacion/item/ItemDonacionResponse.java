package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item;


import java.time.LocalDate;

public record ItemDonacionResponse(
        Long idItemDonacion,
        Long idBien,
        String descripcionBien,
        Integer cantidad,
        Boolean usado,
        LocalDate fechaVencimiento,
        String path_foto
) {}