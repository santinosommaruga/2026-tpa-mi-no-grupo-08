package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.ItemDonacionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ItemDonacionRepositoryImplMemory implements ItemDonacionRepository {
    private final List<ItemDonacion> itemsDonacion = new ArrayList<>();

    @Override
    public Optional<List<ItemDonacion>> findByIDs(List<Long> ids) {
        return Optional.of(itemsDonacion.stream().filter(itemDonado -> ids.contains(itemDonado.getId())).toList());
    }
}
