package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.services.InsigniaService;

import java.util.List;

@Service
public class InsigniaServiceImpl implements InsigniaService {
    private InsigniaRepository insigniaRepository;
    private MisionRepository misionRepository;
    private DonanteRepository donanteRepository;
    private CategoriaRepository categoriaRepository;

    public InsigniaServiceImpl(InsigniaRepository insigniaRepository){
        this.insigniaRepository = insigniaRepository;
    }

    @Override
    public List<Insignia> buscarInsigniasObtenidas(Long id){
        return (categoriaRepository.buscarMisionesDeCategoriaCompletadas(donanteRepository.buscarDonante(id).getCategoria().getId()));
    }
}
