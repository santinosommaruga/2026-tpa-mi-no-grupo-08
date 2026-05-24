package ar.edu.utn.frba.ddsi.donaciones.services.mock;

import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.ItemDonacionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MockServiceImpl implements MockService{
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;
    private final ItemDonacionRepository itemDonacionRepository;
    @Override
    public void mock() {
        //donanteRepository.
    }
}
