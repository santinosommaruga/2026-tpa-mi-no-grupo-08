package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class DonacionSegmentadaRepositoryImplMemory implements DonacionSegmentadaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<DonacionSegmentada> entidades = new ArrayList<>();
    @Override
    public List<DonacionSegmentada> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public DonacionSegmentada findByID(Long idDonacionSegmentada) {
        return null;
    }

    @Override
    public List<DonacionSegmentada> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public List<DonacionSegmentada> findBySubcategoria(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public List<DonacionSegmentada> findByDonacion(Long id) {
        return List.of();
    }

    @Override
    public List<DonacionSegmentada> findByBien(Long id, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public List<DonacionSegmentada> findByEstado(String name, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public List<DonacionSegmentada> findByEstadoEntrega(String name, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
    }

    @Override
    public EstadoDonacionSegmentada actualizarEstado(EstadoDonacionSegmentada nuevoEstado) {
        return null;
    }

    @Override
    public EstadoEntregaDonacionSegmentada actualizarEstadoEntrega(EstadoEntregaDonacionSegmentada nuevoEstado) {
        return null;
    }

    @Override
    public DonacionSegmentada save(DonacionSegmentada donacionSegmentada) {
        return null;
    }

    @Override
    public void delete(Long idDonacionSegmentada) {
        DonacionSegmentada entidad = findByID(idDonacionSegmentada);
        entidades.remove(entidad);
    }
    /*private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<ItemDonacion> entidades = new ArrayList<>();

    protected Long getID(ItemDonacion itemDonacion) {
        return itemDonacion.getId();
    }
    protected void setID(ItemDonacion itemDonacion, Long solicitudResponse) {
        itemDonacion.setId(solicitudResponse);
    }

    @Override
    public List<ItemDonacion> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public ItemDonacion findByID(Long solicitudResponse) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(solicitudResponse)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + solicitudResponse + " en el repositorio"));
    }
    @Override
    public List<ItemDonacion> findByID(List<Long> ids) {
        List<ItemDonacion> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(solicitudResponse -> {
            ItemDonacion entidad = findByID(solicitudResponse);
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
    public void delete(Long solicitudResponse) {
        ItemDonacion entidad = findByID(solicitudResponse);
        entidades.remove(entidad);
    }
    @Override
    public void deleteByDonacionId(Long idDonacion) {
        List<Long> idsAEliminar = this.findAll().stream()
                .filter(item -> idDonacion.equals(item.getIdDonacion()))
                .map(this::getID)
                .toList();
        idsAEliminar.forEach(this::delete);
    }*/
}
