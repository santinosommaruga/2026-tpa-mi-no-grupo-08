package ar.edu.utn.frba.ddsi.clients.dto;

import java.time.LocalDate;

public record DonacionSegmentadaRemotaDTO(
        Long idDonacionSegmentada,
        Long idDonacion,
        Long idDonante,
        Long idSubcategoria,
        Long idBien,
        Float cantidad,
        String unidad,
        String estado,
        LocalDate fechaRegistro
) {}
