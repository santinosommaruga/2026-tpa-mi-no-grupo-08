package ar.edu.utn.frba.ddsi.Repositories.mongo;

import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.spring.EntregaRepositorySpringData;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class EntregaRepositoryImplMongo implements EntregaRepository {

    private final EntregaRepositorySpringData springDataRepository;

    @Override
    public Entrega findById(String id) {
        return springDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la entrega " + id));
    }

    @Override
    public Entrega findByCodigo(String codigo) {
        return springDataRepository.findByCodigoIgnoreCase(codigo).orElse(null);
    }

    @Override
    public List<Entrega> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public List<Entrega> findByRutaId(String rutaId) {
        return springDataRepository.findByRutaId(rutaId);
    }

    @Override
    public List<Entrega> findPendientesSinRuta() {
        return springDataRepository.findByEstadoEntregaAndRutaIdIsNull(EstadoEntrega.PENDIENTE);
    }

    @Override
    public Entrega save(Entrega entrega) {
        return springDataRepository.save(entrega);
    }

    @Override
    public boolean existeParaDonacion(Long idDonacion) {
        return springDataRepository.existsByDonacionId(idDonacion);
    }

    @Override
    public void delete(String id) {
        springDataRepository.deleteById(id);
    }
}
