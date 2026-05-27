package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ItemDonacionRepositoryImplMemory implements ItemDonacionRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    private final List<ItemDonacion> itemsDonacion = new ArrayList<>();

    @Override
    public List<ItemDonacion> findAll() {
        return new ArrayList<>(itemsDonacion);
    }

    @Override
    public Optional<ItemDonacion> findByID(Long id) {
        return itemsDonacion.stream().filter(itemDonacion -> itemDonacion.getId().equals(id)).findFirst();
    }

    @Override
    public ItemDonacion save(ItemDonacion itemDonado) {
        if(itemDonado.getId() == null) {
            itemDonado.setId(generadorId.siguiente());
            itemsDonacion.add(itemDonado);
            return itemDonado;
        }
        delete(itemDonado);
        itemsDonacion.add(itemDonado);
        return itemDonado;
    }

    @Override
    public void delete(ItemDonacion itemDonado) {
        if(itemDonado.getId() == null) return;
        itemsDonacion.removeIf(itemAlmacenado -> itemAlmacenado.getId().equals(itemDonado.getId()));

    }
}
