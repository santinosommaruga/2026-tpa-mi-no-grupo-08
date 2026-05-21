package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.repositories.ItemDonacionEnProcesoRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ItemDonacionServiceImpl implements ItemDonacionService {
    private final ItemDonacionRepository itemDonacionRepository;
    private final ItemDonacionEnProcesoRepository itemDonacionEnProcesoRepository;
}
