package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.services.InsigniaService;

import java.util.List;

@Service
public class InsigniaServiceImpl implements InsigniaService {
    private InsigniaRepository insigniaRepository;

    public InsigniaServiceImpl(InsigniaRepository insigniaRepository){
        this.insigniaRepository = insigniaRepository;
    }

    @Override
    public List<Insignia> buscarInsigniasObtenidas(Long id){
        return insigniaRepository.buscarInsigniasObtenidas(id);
    }
}
