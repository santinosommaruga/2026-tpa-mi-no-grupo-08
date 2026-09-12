package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienRequest;

import java.time.LocalDate;
import java.util.List;

public record DonacionRequest(
    Long idDonacion,
    Long idDonante,
    String descripcion,
    List<BienRequest> bienes
) {}
