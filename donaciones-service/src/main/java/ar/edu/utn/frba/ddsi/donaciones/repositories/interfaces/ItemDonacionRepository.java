package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;

import java.util.List;

public interface ItemDonacionRepository {
    List<ItemDonacion> findAll();
    ItemDonacion findByID(Long id);
    List<ItemDonacion> findByID(List<Long> ids);
    List<ItemDonacion> findByBien(Long idBien);
    ItemDonacion save(ItemDonacion itemDonacion);
    void delete(Long id);
}
