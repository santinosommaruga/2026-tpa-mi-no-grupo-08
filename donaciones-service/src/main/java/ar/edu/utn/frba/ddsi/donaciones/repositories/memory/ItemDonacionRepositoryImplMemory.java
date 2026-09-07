package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class ItemDonacionRepositoryImplMemory implements ItemDonacionRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<ItemDonacion> entidades = new ArrayList<>();

    protected Long getID(ItemDonacion itemDonacion) {
        return itemDonacion.getId();
    }
    protected void setID(ItemDonacion itemDonacion, Long id) {
        itemDonacion.setId(id);
    }

    @Override
    public List<ItemDonacion> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public ItemDonacion findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<ItemDonacion> findByID(List<Long> ids) {
        List<ItemDonacion> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            ItemDonacion entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public ItemDonacion save(ItemDonacion entidad) {
        if(getID(entidad) == null) {
            setID(entidad, generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(getID(entidad));
        entidades.add(entidad);
        return entidad;
    }
    @Override
    public void delete(Long id) {
        ItemDonacion entidad = findByID(id);
        entidades.remove(entidad);
    }
    @Override
    public void deleteByDonacionId(Long idDonacion) {
        List<Long> idsAEliminar = this.findAll().stream()
                .filter(item -> idDonacion.equals(item.getIdDonacion()))
                .map(this::getID)
                .toList();
        idsAEliminar.forEach(this::delete);
    }
}
