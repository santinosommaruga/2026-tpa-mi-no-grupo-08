package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;

public interface EntregaRepository {
    Entrega findById(String id);
    Entrega findByCodigo(String codigo);
    List<Entrega> findAll();
    List<Entrega> findByRutaId(String rutaId);
    List<Entrega> findPendientesSinRuta();
    void save(Entrega entrega);
    void delete(String id);
    void iniciarTraslado(String id, EntregaDTO entregaDTO);
    void completarEntrega(String id, EntregaDTO entregaDTO);
    void noRecibida(String id, EntregaDTO entregaDTO);
    void vueltaDeposito(String id, EntregaDTO entregaDTO);
    List<Entrega> obtenerEntregas();
    Entrega obtenerEntrega(String id);
}
