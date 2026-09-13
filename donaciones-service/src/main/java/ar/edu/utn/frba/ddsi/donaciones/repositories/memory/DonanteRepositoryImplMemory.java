package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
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
public class DonanteRepositoryImplMemory implements DonanteRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Donante> entidades = new ArrayList<>();
    @Override
    public List<Donante> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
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
    public Donante findByID(Long idDonante) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(idDonante)).findFirst().orElse(null);
    }

    @Override
    public List<Donante> findByID(List<Long> idsDonantes) {
        List<Donante> entidadesEncontradas = new ArrayList<>();
        if(idsDonantes == null || idsDonantes.isEmpty()) return entidadesEncontradas;
        idsDonantes.forEach(id -> {
            Donante entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }

    @Override
    public List<Donante> findByTipo(TipoDonante tipo) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donante -> Objects.equals(donante.getTipoDonante().name(), tipo.name()))
                .toList();
    }

    @Override
    public List<Donante> findByTipoJuridico(TipoJuridico tipoJuridico) {
        if (entidades == null || entidades.isEmpty()) {
            return List.of();
        }
        return entidades.stream()
                .filter(donante -> donante.getTipoDonante() == TipoDonante.JURIDICO)
                .filter(donante -> Objects.equals(donante.getTipoJuridico().name(), tipoJuridico.name()))
                .toList();
    }

    @Override
    public Donante save(Donante entidad) {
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
    public List<Donante> saveAll(List<Donante> donantes) {
        donantes.forEach(this::save);
        return donantes;
    }

    @Override
    public void delete(Long idDonante) {
        Donante entidad = findByID(idDonante);
        entidades.remove(entidad);
    }
}
