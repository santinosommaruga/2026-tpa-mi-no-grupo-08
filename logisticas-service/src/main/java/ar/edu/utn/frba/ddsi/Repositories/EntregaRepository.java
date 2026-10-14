package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;

public interface EntregaRepository {
    Entrega findById(String id);
    Entrega findByCodigo(String codigo);
    List<Entrega> findAll();
    List<Entrega> findByRutaId(String rutaId);
    List<Entrega> findPendientesSinRuta();
    Entrega save(Entrega entrega);
    boolean existeParaDonacion(Long idDonacion);
    void delete(String id);
}
