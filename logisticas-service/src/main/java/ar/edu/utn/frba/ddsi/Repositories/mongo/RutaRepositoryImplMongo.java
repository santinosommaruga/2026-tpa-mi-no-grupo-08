package ar.edu.utn.frba.ddsi.Repositories.mongo;

import ar.edu.utn.frba.ddsi.Exceptions.RutaInexistenteException;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Repositories.spring.RutaRepositorySpringData;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class RutaRepositoryImplMongo implements RutaRepository {

    private final RutaRepositorySpringData springDataRepository;

    @Override
    public List<Ruta> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Ruta findById(String id) {
        return springDataRepository.findById(id)
                .orElseThrow(() -> new RutaInexistenteException("No se encontró la ruta " + id));
    }

    @Override
    public Optional<Ruta> findEnCursoPorPatente(String patente) {
        return springDataRepository.findFirstByPatenteCamionAndEstadoOrderByFechaDesc(patente, EstadoRuta.EN_CURSO);
    }

    @Override
    public Optional<Ruta> findActualPorPatente(String patente) {
        return findEnCursoPorPatente(patente)
                .or(() -> springDataRepository.findFirstByPatenteCamionAndEstadoOrderByFechaAsc(patente, EstadoRuta.PLANIFICADA));
    }

    @Override
    public boolean existe(String idPlanificacion, String idRutaExterna) {
        return springDataRepository.existsByIdPlanificacionAndIdRutaExterna(idPlanificacion, idRutaExterna);
    }

    @Override
    public boolean tieneRutaActiva(String patente) {
        return springDataRepository.existsByPatenteCamionIgnoreCaseAndEstadoIn(patente, List.of(EstadoRuta.PLANIFICADA, EstadoRuta.EN_CURSO));
    }

    @Override
    public Ruta save(Ruta ruta) {
        return springDataRepository.save(ruta);
    }

    @Override
    public void delete(String id) {
        springDataRepository.deleteById(id);
    }
}
