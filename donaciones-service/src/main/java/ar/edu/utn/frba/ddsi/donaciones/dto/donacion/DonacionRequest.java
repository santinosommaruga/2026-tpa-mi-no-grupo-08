package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;

import java.time.LocalDate;
import java.util.List;

public record DonacionRequest(
    DonanteRequest donante,
    String descripcion,
    List<ItemDonacionRequest> items,
    LocalDate fecha
) {
    public DonacionRequest {
        if(fecha == null) fecha = LocalDate.now();
    }
}
