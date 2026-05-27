package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.services.MisionService;

import java.util.List;

@Service
public class MisionServiceImpl implements MisionService {
    private MisionRepository misionRepository;
    private DonanteRepository donanteRepository;
    private CategoriaRepository categoriaRepository;

    public MisionServiceImpl(MisionRepository misionRepository){
        this.misionRepository = misionRepository;
    }

    @Override
    public List<Mision> buscarMisionesCompletadas(Long id){
        return categoriaRepository.buscarMisionesDeCategoriaCompletadas(donanteRepository.buscarDonante(id).getCategoria().getId());
    }
}
