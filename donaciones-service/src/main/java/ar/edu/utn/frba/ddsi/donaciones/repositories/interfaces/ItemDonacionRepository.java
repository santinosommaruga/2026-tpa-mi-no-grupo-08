package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;

import java.util.List;

public interface ItemDonacionRepository{
    List<ItemDonacion> findAll();
    List<ItemDonacion> findByID(List<Long> ids);
    ItemDonacion findByID(Long id);
    ItemDonacion save(ItemDonacion entidad);
    void delete(Long id);
    void deleteByDonacionId(Long idDonacion);
}
