package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.services.MisionService;

import java.util.List;

@Service
public class MisionServiceImpl implements MisionService {
    private MisionRepository misionRepository;

    public MisionServiceImpl(MisionRepository misionRepository){
        this.misionRepository = misionRepository;
    }

    @Override
    public List<Mision> buscarMisionesCompletadas(Long id){
        return null;
    }
}
