package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

public interface EntregaRepository {
    Entrega findById(Long id);

    void save(Entrega entrega);
}
