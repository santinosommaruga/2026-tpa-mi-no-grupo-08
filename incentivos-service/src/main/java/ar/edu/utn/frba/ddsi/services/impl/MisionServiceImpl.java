package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.services.MisionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MisionServiceImpl implements MisionService {
    private MisionRepository misionRepository;
    private DonanteRepository donanteRepository;
    private CategoriaRepository categoriaRepository;

    public MisionServiceImpl(MisionRepository misionRepository, DonanteRepository donanteRepository, CategoriaRepository categoriaRepository) {
        this.misionRepository = misionRepository;
        this.donanteRepository = donanteRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override

    @Transactional(readOnly = true)
    public List<Mision> buscarMisionesCompletadas(Long id){
        Donante donante = donanteRepository.buscarDonante(id);
        List <Mision> misiones = donante.getCategorias().stream().flatMap(categoria -> categoria.getMisiones().stream()).toList();
        return misiones.stream().filter(mision -> mision.getEstado() == EstadoMision.COMPLETADA).toList();
    }
}
