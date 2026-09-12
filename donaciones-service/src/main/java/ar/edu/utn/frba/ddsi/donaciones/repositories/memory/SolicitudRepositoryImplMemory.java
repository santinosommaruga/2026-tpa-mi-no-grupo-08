package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
@AllArgsConstructor
public class SolicitudRepositoryImplMemory implements SolicitudRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Solicitud> entidades = new ArrayList<>();
    @Override
    public List<Solicitud> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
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
    public Solicitud findByID(Long idSolicitud) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idSolicitud)).findFirst().orElse(null);
    }

    @Override
    public List<Solicitud> findByID(List<Long> idsSolicitudes) {
        List<Solicitud> entidadesEncontradas = new ArrayList<>();
        if(idsSolicitudes == null || idsSolicitudes.isEmpty()) return entidadesEncontradas;
        idsSolicitudes.forEach(id -> {
            Solicitud entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public List<Solicitud> findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(solicitud -> Objects.equals(solicitud.getEstadoSolicitud().name(), estado))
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
    public List<Solicitud> findByPlazo(String plazo, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(solicitud -> Objects.equals(solicitud.getTipoPlazoSolicitud().name(), plazo))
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
    public List<Solicitud> findByTipo(String tipo, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(solicitud -> Objects.equals(solicitud.getTipoSolicitud().name(), tipo))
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
    public List<Solicitud> findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(solicitud -> Objects.equals(solicitud.getEntidadSolicitante().getId(), idEntidadBeneficiaria))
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
    public Solicitud save(Solicitud entidad) {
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
    public EstadoSolicitud actualizarEstado(EstadoSolicitud estadoSolicitud) {
        if(estadoSolicitud.getId() == null) estadoSolicitud.setId(generadorId.siguiente());
        Solicitud entidad = findByID(estadoSolicitud.getIdSolicitud());
        entidad.setEstadoSolicitud(estadoSolicitud.getEstadoSolicitud());
        entidad.agregarEstado(estadoSolicitud);
        return estadoSolicitud;
    }

    @Override
    public void delete(Long idSolicitud) {
        Solicitud entidad = findByID(idSolicitud);
        entidades.remove(entidad);
    }
}
