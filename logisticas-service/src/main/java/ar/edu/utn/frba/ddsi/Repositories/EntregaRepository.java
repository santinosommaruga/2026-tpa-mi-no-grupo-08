package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;

public interface EntregaRepository {
    Entrega findById(Long id);
    Entrega findByCodigo(String codigo);
    List<Entrega> findAll();
    void save(Entrega entrega);
    void delete(Long id);
    void iniciarTraslado(long id, EntregaDTO entregaDTO);
    void completarEntrega(long id, EntregaDTO entregaDTO);
    void noRecibida(long id, EntregaDTO entregaDTO);
    void vueltaDeposito(long id, EntregaDTO entregaDTO);
    List<Entrega> obtenerEntregas();
    Entrega obtenerEntrega(Long id);
}
