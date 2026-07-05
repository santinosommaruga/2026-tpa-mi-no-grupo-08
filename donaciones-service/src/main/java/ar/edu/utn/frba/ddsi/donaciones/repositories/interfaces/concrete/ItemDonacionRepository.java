package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;

public interface ItemDonacionRepository extends GenericRepository<ItemDonacion> {
    void deleteByDonacionId(Long idDonacion);
}
