package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.repositories.*;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;
    private final ItemDonacionRepository itemDonacionRepository;
    private final ItemDonacionEnProcesoRepository itemDonacionEnProcesoRepository;
    private final BienRepository bienRepository;
}
