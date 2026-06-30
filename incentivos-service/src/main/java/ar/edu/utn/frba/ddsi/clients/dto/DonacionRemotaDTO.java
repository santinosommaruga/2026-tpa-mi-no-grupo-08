package ar.edu.utn.frba.ddsi.clients.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DonacionRemotaDTO(
        Long id,
        LocalDateTime fecha,
        String estadoDonacion,
        List<ItemDonacionRemotoDTO> itemsDonacion
) {}