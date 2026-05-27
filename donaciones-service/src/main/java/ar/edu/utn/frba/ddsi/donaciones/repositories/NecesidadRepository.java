package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;

import java.util.List;
import java.util.Optional;

public interface NecesidadRepository {
    List<ItemNecesidad> findAll();
    Optional<ItemNecesidad> findByID(Long id);
    ItemNecesidad save(ItemNecesidad necesidad);
    void delete(ItemNecesidad necesidad);
}
