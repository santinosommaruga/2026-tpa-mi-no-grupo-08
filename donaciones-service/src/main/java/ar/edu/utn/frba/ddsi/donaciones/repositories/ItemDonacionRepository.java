package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;

import java.util.List;
import java.util.Optional;

public interface ItemDonacionRepository {
    Optional<List<ItemDonacion>> findByIDs(List<Long> ids);
}
