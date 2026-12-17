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
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Repository
@AllArgsConstructor
@Profile("test")
public class DonanteRepositoryImplMemory implements DonanteRepository {

    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Donante> entidades = new ArrayList<>();

    @Override
    public List<Donante> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        if (entidades == null || entidades.isEmpty()) return List.of();
        return entidades.stream().filter(d -> {
            LocalDate f = d.getFechaRegistro();
            if (fechaInicio != null && fechaFin != null) return !f.isBefore(fechaInicio) && !f.isAfter(fechaFin);
            if (fechaInicio != null) return !f.isBefore(fechaInicio);
            if (fechaFin != null) return !f.isAfter(fechaFin);
            return true;
        }).toList();
    }

    @Override
    public List<Donante> searchByName(String search, int maxResults) {
        String[] palabras = search.trim().toLowerCase(Locale.ROOT).split("\\s+");
        return entidades.stream()
                .filter(d -> d.getNombreORazonSocial() != null)
                .filter(d -> {
                    String nombre = d.getNombreORazonSocial().toLowerCase(Locale.ROOT);
                    return Arrays.stream(palabras).allMatch(nombre::contains);
                })
                .sorted(Comparator.comparing(
                        Donante::getNombreORazonSocial,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .limit(maxResults)
                .toList();
    }

    @Override
    public Donante findByID(Long idDonante) {
        return entidades.stream().filter(e -> e.getId().equals(idDonante)).findFirst().orElse(null);
    }

    @Override
    public List<Donante> findByID(List<Long> idsDonantes) {
        if (idsDonantes == null || idsDonantes.isEmpty()) return List.of();
        return idsDonantes.stream().map(this::findByID).filter(Objects::nonNull).toList();
    }

    @Override
    public List<Donante> findByTipo(TipoDonante tipo) {
        if (entidades == null || entidades.isEmpty()) return List.of();
        return entidades.stream().filter(d -> Objects.equals(d.getTipoDonante(), tipo)).toList();
    }

    @Override
    public List<Donante> findByTipoJuridico(TipoJuridico tipoJuridico) {
        if (entidades == null || entidades.isEmpty()) return List.of();
        return entidades.stream().filter(d -> Objects.equals(d.getTipoJuridico(), tipoJuridico)).toList();
    }

    @Override
    public Donante findByDocumentoOCuil(Long documentoOCuil) {
        if (documentoOCuil == null || entidades == null) return null;
        return entidades.stream().filter(d -> Objects.equals(d.getDocumentoOCuil(), documentoOCuil)).findFirst().orElse(null);
    }

    @Override
    public Donante save(Donante entidad) {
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
    public List<Donante> saveAll(List<Donante> donantes) {
        donantes.forEach(this::save);
        return donantes;
    }

    @Override
    public void delete(Long idDonante) {
        Donante entidad = findByID(idDonante);
        if (entidad != null) entidades.remove(entidad);
    }

    @Override
    public List<Donante> buscar(String texto, int limite) {
        String buscado = texto.toLowerCase();
        return entidades.stream()
                .filter(d -> (d.getNombreORazonSocial() != null && d.getNombreORazonSocial().toLowerCase().contains(buscado))
                        || String.valueOf(d.getDocumentoOCuil()).equals(texto))
                .limit(limite)
                .toList();
    }
}
