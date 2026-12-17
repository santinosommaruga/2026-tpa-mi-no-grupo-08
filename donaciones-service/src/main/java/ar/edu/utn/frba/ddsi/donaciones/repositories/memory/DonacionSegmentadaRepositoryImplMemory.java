package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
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
public class DonacionSegmentadaRepositoryImplMemory implements DonacionSegmentadaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<DonacionSegmentada> entidades = new ArrayList<>();
    @Override
    public List<DonacionSegmentada> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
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
    public DonacionSegmentada findByID(Long idDonacionSegmentada) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idDonacionSegmentada)).findFirst().orElse(null);
    }

    @Override
    public List<DonacionSegmentada> findByID(List<Long> idsDonacionesSegmentadas) {
        List<DonacionSegmentada> entidadesEncontradas = new ArrayList<>();
        if(idsDonacionesSegmentadas == null || idsDonacionesSegmentadas.isEmpty()) return entidadesEncontradas;
        idsDonacionesSegmentadas.forEach(solicitudResponse -> {
            DonacionSegmentada entidad = findByID(solicitudResponse);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public List<DonacionSegmentada> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacionSegmentada -> Objects.equals(donacionSegmentada.getDonante().getId(), idDonante))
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
    public List<DonacionSegmentada> findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacionSegmentada -> Objects.equals(donacionSegmentada.getSubcategoria().getId(), idSubcategoria))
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
    public List<DonacionSegmentada> findByDonacion(Long idDonacion) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacionSegmentada -> Objects.equals(donacionSegmentada.getDonacion().getId(), idDonacion))
                .toList();
    }

    @Override
    public List<DonacionSegmentada> findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
        /*if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacion -> Objects.equals(donacion.getBien().getId(), idBien))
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
                .toList();*/
    }
    @Override
    public List<DonacionSegmentada> findByEstado(TipoEstadoDonacion estado, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacion -> Objects.equals(donacion.getEstadoActual().name(), estado.name()))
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
    public List<DonacionSegmentada> findByEstadoEntrega(TipoEstadoDonacion estado, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacion -> {
                    List<EstadoEntregaDonacionSegmentada> historial = donacion.getHistorialEntregas();

                    if (historial == null || historial.isEmpty()) {
                        return false;
                    }
                    EstadoEntregaDonacionSegmentada entregaActual = historial.getLast();
                    return Objects.equals(entregaActual.getEstado().name(), estado.name());
                })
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
    public EstadoDonacionSegmentada actualizarEstado(EstadoDonacionSegmentada nuevoEstado) {
        if(nuevoEstado.getId() == null) nuevoEstado.setId(generadorId.siguiente());
        DonacionSegmentada entidad = findByID(nuevoEstado.getIdDonacionSegmentada());
        entidad.setEstadoActual(nuevoEstado.getEstado());
        entidad.agregarEstado(nuevoEstado);
        return nuevoEstado;
    }

    @Override
    public EstadoEntregaDonacionSegmentada actualizarEstadoEntrega(EstadoEntregaDonacionSegmentada nuevoEstado) {
        if(nuevoEstado.getId() == null) nuevoEstado.setId(generadorId.siguiente());
        DonacionSegmentada entidad = findByID(nuevoEstado.getIdDonacionSegmentada());
        entidad.setEstadoActual(nuevoEstado.getEstado());
        entidad.agregarEstadoEntrega(nuevoEstado);
        return nuevoEstado;
    }

    @Override
    public DonacionSegmentada save(DonacionSegmentada entidad) {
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
    public void delete(Long idDonacionSegmentada) {
        DonacionSegmentada entidad = findByID(idDonacionSegmentada);
        entidades.remove(entidad);
    }

  @Override
  public List<DonacionSegmentada> findByTipoEstadoDonacion(TipoEstadoDonacion estado) {
    return this.entidades.stream()
        .filter(d -> d.getEstadoActual() == estado)
        .toList();
  }

    @Override
    public List<DonacionSegmentada> findDestacadas(TipoEstadoDonacion estado, LocalDate desde, int limite) {
        return findByTipoEstadoDonacion(estado).stream()
                .filter(d -> desde == null || (d.getFechaRegistro() != null && !d.getFechaRegistro().isBefore(desde)))
                .sorted(java.util.Comparator.comparing(DonacionSegmentada::getCantidad,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .limit(limite)
                .toList();
    }

  @Override
  public List<DonacionSegmentada> findByTipoEstadoDonacion(TipoEstadoDonacion estado, int pagina, int tamanio) {
    return findByTipoEstadoDonacion(estado).stream()
        .sorted(java.util.Comparator
            .comparing(DonacionSegmentada::getFechaRegistro, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder()))
            .thenComparing(DonacionSegmentada::getId, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
        .skip((long) pagina * tamanio)
        .limit(tamanio)
        .toList();
  }

  @Override
  public long countByTipoEstadoDonacion(TipoEstadoDonacion estado) {
    return findByTipoEstadoDonacion(estado).size();
  }
}
