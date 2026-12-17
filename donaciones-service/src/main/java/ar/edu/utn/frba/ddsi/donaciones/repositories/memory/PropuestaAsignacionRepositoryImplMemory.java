package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
@AllArgsConstructor
@NoArgsConstructor
@Profile("test")
public class PropuestaAsignacionRepositoryImplMemory implements PropuestaAsignacionRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<PropuestaAsignacion> entidades = new ArrayList<>();

    @Override
    public List<PropuestaAsignacion> findAll() {
        return new ArrayList<>(entidades);
    }

    @Override
    public PropuestaAsignacion findById(Long idPropuesta) {
        return entidades.stream()
                .filter(entidad -> Objects.equals(entidad.getId(), idPropuesta))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<PropuestaAsignacion> findById(List<Long> idsPropuestas) {
        List<PropuestaAsignacion> entidadesEncontradas = new ArrayList<>();
        if (idsPropuestas == null || idsPropuestas.isEmpty()) return entidadesEncontradas;
        idsPropuestas.forEach(id -> {
            PropuestaAsignacion entidad = findById(id);
            if (entidad != null) {
                entidadesEncontradas.add(entidad);
            }
        });
        return entidadesEncontradas;
    }

    @Override
    public List<PropuestaAsignacion> findByDonacion(Long idDonacion) {
        if (entidades == null || entidades.isEmpty()) return List.of();
        return entidades.stream()
                .filter(p -> p.getDonacion() != null && Objects.equals(p.getDonacion().getId(), idDonacion))
                .toList();
    }

    @Override
    public List<PropuestaAsignacion> findByNecesidad(Long idNecesidad) {
        if (entidades == null || entidades.isEmpty()) return List.of();
        return entidades.stream()
                .filter(p -> p.getNecesidad() != null && Objects.equals(p.getNecesidad().getId(), idNecesidad))
                .toList();
    }

    @Override
    public List<PropuestaAsignacion> findByVigenteTrue() {
        if (entidades == null || entidades.isEmpty()) return List.of();
        return entidades.stream()
                .filter(p -> p != null && p.isVigente())
                .toList();
    }

    @Override
    public PropuestaAsignacion save(PropuestaAsignacion entidad) {
        if (entidad.getId() == null) {
            entidad.setId(generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(entidad.getId());
        entidades.add(entidad);
        return entidad;
    }

    @Override
    public List<PropuestaAsignacion> saveAll(List<PropuestaAsignacion> propuestas) {
        if (propuestas == null || propuestas.isEmpty()) return List.of();
        return propuestas.stream().map(this::save).toList();
    }

    @Override
    public void delete(Long idPropuesta) {
        PropuestaAsignacion entidad = findById(idPropuesta);
        if (entidad != null) {
            entidades.remove(entidad);
        }
    }

    @Override
    public PropuestaAsignacion findByDonacionAsignada(Long idDonacionSegmentada) {
        return null;
    }

    @Override
    public List<PropuestaAsignacion> findVigentesByDonaciones(List<Long> idsDonaciones) {
        if (idsDonaciones == null || idsDonaciones.isEmpty()) return List.of();
        return findByVigenteTrue().stream()
            .filter(p -> p.getDonacion() != null && idsDonaciones.contains(p.getDonacion().getId()))
            .toList();
    }
}
