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

        Categoria categoriaActual = donante.getCategorias().stream()
                .filter(categoria -> categoria.getEstado() == EstadoCategoria.ACTUAL)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("El donante no tiene categoria activa"));

        List<Mision> misiones = categoriaActual.getMisiones();
        Mision misionActual = misiones.stream()
                .filter(mision -> mision.getEstado() == EstadoMision.EN_CURSO)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("El donante no tiene mision activa"));

        misionActual.chequearProgreso(donante);
        categoriaActual.chequearCategoria(donante);

        if (misionActual.getEstado() == EstadoMision.COMPLETADA) {
            // Desbloquear la siguiente mision solo si existe y la categoria sigue en curso
            if (categoriaActual.getEstado() != EstadoCategoria.COMPLETADA) {
                int indiceSiguiente = misiones.indexOf(misionActual) + 1;
                if (indiceSiguiente < misiones.size()) {
                    misiones.get(indiceSiguiente).cambiarEstado(EstadoMision.EN_CURSO);
                }
            }
            insigniaService.publicarInsignia(misionActual.getInsignia());
        }

        donanteRepository.save(donante);
    }
}
