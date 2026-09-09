package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;

import java.time.LocalDate;
import java.util.List;

public record DonacionRequest(
    Long idDonacion,
    Long idDonante,
    String descripcion,
    LocalDate fecha,
    List<BienRequest> bienes
) {
    public DonacionRequest {
        if(fecha == null) fecha = LocalDate.now();
    }
}
