package ar.edu.utn.frba.ddsi.Repositories;

import ar.edu.utn.frba.ddsi.models.entities.Camion;

import java.util.List;

public interface CamionRepository {
    Camion findById(String id);
    Camion findByPatente(String patente);
    Camion findByIdChofer(Long idChofer);
    List<Camion> findAll();
    Camion save(Camion camion);
    void delete(String id);
}
