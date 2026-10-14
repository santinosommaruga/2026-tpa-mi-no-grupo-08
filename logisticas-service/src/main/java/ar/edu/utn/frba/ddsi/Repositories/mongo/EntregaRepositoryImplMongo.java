package ar.edu.utn.frba.ddsi.Repositories.mongo;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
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
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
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
    public void save(Entrega entrega) {
        springDataRepository.save(entrega);
    }

    @Override
    public void delete(String id) {
        springDataRepository.deleteById(id);
    }

    // A diferencia de la implementación en memoria, acá hay que hacer save()
    // después de cada cambio de estado; si no, el cambio no llega a Mongo.
    @Override
    public void iniciarTraslado(String id, EntregaDTO entregaDTO) {
        Entrega entrega = findById(id);
        entrega.iniciarTraslado();
        save(entrega);
    }

    @Override
    public void completarEntrega(String id, EntregaDTO entregaDTO) {
        Entrega entrega = findById(id);
        // TODO: EntregaDTO todavía no trae las fotos de la entrega
        entrega.marcarEntregada(null);
        save(entrega);
    }

    @Override
    public void noRecibida(String id, EntregaDTO entregaDTO) {
        Entrega entrega = findById(id);
        entrega.marcarNoRecibida();
        save(entrega);
    }

    @Override
    public void vueltaDeposito(String id, EntregaDTO entregaDTO) {
        Entrega entrega = findById(id);
        entrega.regresarADeposito();
        save(entrega);
    }

    @Override
    public List<Entrega> obtenerEntregas() {
        return findAll();
    }

    @Override
    public Entrega obtenerEntrega(String id) {
        return findById(id);
    }
}
