package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.services.DonacionService;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionServiceImpl implements DonacionService {
    DonanteRepository donanteRepository;
    InsigniaService insigniaService;

    public DonacionServiceImpl(DonanteRepository donanteRepository, InsigniaService insigniaService){
        this.donanteRepository = donanteRepository;
        this.insigniaService = insigniaService;
    }

    @Override
    public void chequearEstadoMisionYCategoria(Long id) {
        Donante donante = donanteRepository.findById(id);
        Categoria categoriaActual = donante.getCategorias().stream().filter(categoria -> categoria.getEstado() == EstadoCategoria.ACTUAL).findFirst().orElseThrow(() -> new RuntimeException("El donante no tiene categoria activa"));
        Mision misionActual = categoriaActual.getMisiones().stream().filter(mision -> mision.getEstado() == EstadoMision.EN_CURSO).findFirst().orElseThrow(() -> new RuntimeException("El donante no tiene mision activa"));
        misionActual.chequearProgreso(donante);
        categoriaActual.chequearCategoria(donante);
        if (categoriaActual.getEstado() != EstadoCategoria.COMPLETADA && misionActual.getEstado() == EstadoMision.COMPLETADA){
            categoriaActual.getMisiones().get(categoriaActual.getMisiones().indexOf(misionActual) + 1).cambiarEstado(EstadoMision.EN_CURSO);
        }
        if(misionActual.getEstado() == EstadoMision.COMPLETADA){
            Insignia insignia = misionActual.getInsignia();
            insigniaService.publicarInsignia(insigniaService.toDTO(insignia));
        }
        donanteRepository.save(donante);
    }
}
