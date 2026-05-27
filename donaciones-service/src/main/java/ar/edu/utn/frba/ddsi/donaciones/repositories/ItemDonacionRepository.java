package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;

import java.util.List;
import java.util.Optional;

public interface ItemDonacionRepository {
    List<ItemDonacion> findAll();
    Optional<ItemDonacion> findByID(Long id);
    ItemDonacion save(ItemDonacion itemDonado);
    void delete(ItemDonacion itemDonado);
}
