package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
@AllArgsConstructor
@Profile("test")
public class NecesidadRepositoryImplMemory implements NecesidadRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Necesidad> entidades = new ArrayList<>();
    @Override
    public List<Necesidad> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacion -> {
                    LocalDate fecha = donacion.getFechaRegistro();
                    if (fechaInicio != null && fechaFin != null) {
                        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin);
                    } else if (fechaInicio != null) {
                        return !fecha.isBefore(fechaInicio);
                    } else if (fechaFin != null) {
                        return !fecha.isAfter(fechaFin);
                    }
                    return true;
                })
                .toList();
    }

    @Override
    public List<Necesidad> findByID(List<Long> idsNecesidades) {
        List<Necesidad> entidadesEncontradas = new ArrayList<>();
        if(idsNecesidades == null || idsNecesidades.isEmpty()) return entidadesEncontradas;
        idsNecesidades.forEach(id -> {
            Necesidad entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public Necesidad findByID(Long idNecesidad) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idNecesidad)).findFirst().orElse(null);
    }

    @Override
    public List<Necesidad> findBySolicitud(Long idSolicitud) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(necesidad -> Objects.equals(necesidad.getSolicitud().getId(), idSolicitud))
                .toList();
    }

    @Override
    public List<Necesidad> findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(necesidad -> Objects.equals(necesidad.getTipoEstadoNecesidad().name(), estado))
                .filter(necesidad -> {
                    LocalDate fecha = necesidad.getFechaRegistro();
                    if (fechaInicio != null && fechaFin != null) {
                        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin);
                    } else if (fechaInicio != null) {
                        return !fecha.isBefore(fechaInicio);
                    } else if (fechaFin != null) {
                        return !fecha.isAfter(fechaFin);
                    }
                    return true;
                })
                .toList();
    }

    @Override
    public List<Necesidad> findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(necesidad -> Objects.equals(necesidad.getSubcategoria().getId(), idSubcategoria))
                .filter(necesidad -> {
                    LocalDate fecha = necesidad.getFechaRegistro();
                    if (fechaInicio != null && fechaFin != null) {
                        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin);
                    } else if (fechaInicio != null) {
                        return !fecha.isBefore(fechaInicio);
                    } else if (fechaFin != null) {
                        return !fecha.isAfter(fechaFin);
                    }
                    return true;
                })
                .toList();
    }

    @Override
    public EstadoNecesidad actualizarEstado(EstadoNecesidad estadoNecesidad) {
        if(estadoNecesidad.getId() == null) estadoNecesidad.setId(generadorId.siguiente());
        Necesidad entidad = findByID(estadoNecesidad.getIdNecesidad());
        entidad.setTipoEstadoNecesidad(estadoNecesidad.getTipoEstadoNecesidad());
        entidad.agregarEstado(estadoNecesidad);
        return estadoNecesidad;
    }

    @Override
    public Necesidad save(Necesidad entidad) {
        if(entidad.getId() == null) {
            entidad.setId(generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(entidad.getId());
        entidades.add(entidad);
        return entidad;
    }

    @Override
    public void delete(Long idNecesidad) {
        Necesidad entidad = findByID(idNecesidad);
        entidades.remove(entidad);
    }

    @Override
    public List<Necesidad> findNecesidadesActivas() {
        return List.of();
    }
}
