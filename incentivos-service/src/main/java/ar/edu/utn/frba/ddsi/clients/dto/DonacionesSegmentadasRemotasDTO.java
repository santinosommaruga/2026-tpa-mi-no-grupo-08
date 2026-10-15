package ar.edu.utn.frba.ddsi.clients.dto;

import java.util.List;

public record DonacionesSegmentadasRemotasDTO(
        Long idDonante,
        List<DonacionSegmentadaRemotaDTO> donacionesSegmentadas
) {}
