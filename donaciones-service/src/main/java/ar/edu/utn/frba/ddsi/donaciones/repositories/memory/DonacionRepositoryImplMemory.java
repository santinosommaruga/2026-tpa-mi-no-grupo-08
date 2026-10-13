package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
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
public class DonacionRepositoryImplMemory implements DonacionRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Donacion> entidades = new ArrayList<>();
    @Override
    public List<Donacion> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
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
    public Donacion findByID(Long idDonacion) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idDonacion)).findFirst().orElse(null);
    }

    @Override
    public List<Donacion> findByID(List<Long> idsDonaciones) {
        List<Donacion> entidadesEncontradas = new ArrayList<>();
        idsDonaciones.forEach(id -> {
            Donacion entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public List<Donacion> findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        return List.of();
        /*if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacion ->
                        donacion.getBienes()
                        .stream().anyMatch(bien -> bien.getId().equals(idBien)))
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
    public List<Donacion> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donacion -> Objects.equals(donacion.getDonante().getId(), idDonante))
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
    public Donacion save(Donacion entidad) {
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
    public void delete(Long idDonacion) {
        Donacion entidad = findByID(idDonacion);
        entidades.remove(entidad);

    }
}
