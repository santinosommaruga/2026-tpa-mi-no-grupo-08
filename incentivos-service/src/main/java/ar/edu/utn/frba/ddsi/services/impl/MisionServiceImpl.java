package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.services.MisionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MisionServiceImpl implements MisionService {
    private final MisionRepository misionRepository;
    private final DonanteRepository donanteRepository;

    public MisionServiceImpl(MisionRepository misionRepository, DonanteRepository donanteRepository) {
        this.misionRepository = misionRepository;
        this.donanteRepository = donanteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mision> buscarMisionesCompletadas(Long id){
        donanteRepository.findById(id);
        return misionRepository.buscarMisionesCompletadas(id);
    }
}
