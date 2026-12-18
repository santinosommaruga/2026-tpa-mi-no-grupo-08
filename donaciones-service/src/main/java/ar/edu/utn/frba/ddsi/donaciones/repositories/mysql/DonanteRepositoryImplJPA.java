package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.DonanteRepositorySpringData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.PageRequest;
import java.util.Arrays;
import java.util.stream.Collectors;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class DonanteRepositoryImplJPA implements DonanteRepository {

    private final DonanteRepositorySpringData springDataRepository;
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Donante> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findAllByRangoFechas(fechaInicio, fechaFin);
    }

    @Override
    public List<Donante> searchByName(String search, int maxResults) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Donante> query = criteriaBuilder.createQuery(Donante.class);
        Root<Donante> donante = query.from(Donante.class);
        List<Predicate> palabras = new ArrayList<>();

        Arrays.stream(search.trim().toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(palabra -> !palabra.isBlank())
                .forEach(palabra -> {
                    String patron = "%" + palabra
                            .replace("\\", "\\\\")
                            .replace("%", "\\%")
                            .replace("_", "\\_") + "%";
                    palabras.add(criteriaBuilder.like(
                            criteriaBuilder.lower(donante.get("nombreORazonSocial")), patron, '\\'));
                });

        query.select(donante)
                .where(criteriaBuilder.and(palabras.toArray(Predicate[]::new)))
                .orderBy(criteriaBuilder.asc(criteriaBuilder.lower(donante.get("nombreORazonSocial"))));

        return entityManager.createQuery(query)
                .setMaxResults(maxResults)
                .getResultList();
    }

    @Override
    public Donante findByID(Long idDonante) {
        return springDataRepository.findById(idDonante).orElse(null);
    }

    @Override
    public List<Donante> findByID(List<Long> idsDonantes) {
        if (idsDonantes == null || idsDonantes.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsDonantes);
    }

    @Override
    public List<Donante> findByTipo(TipoDonante tipo) {
        return springDataRepository.findByTipoNombre(tipo);
    }

    @Override
    public List<Donante> findByTipoJuridico(TipoJuridico tipoJuridico) {
        return springDataRepository.findByTipoJuridicoNombre(tipoJuridico);
    }

    @Override
    public Donante findByDocumentoOCuil(Long documentoOCuil) {
        if (documentoOCuil == null) return null;
        return springDataRepository.findByDocumentoOCuilWithContactos(documentoOCuil).orElse(null);
    }

    @Override
    public Donante save(Donante entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public List<Donante> saveAll(List<Donante> donantes) {
        return springDataRepository.saveAll(donantes);
    }

    @Override
    public void delete(Long idDonante) {
        springDataRepository.deleteById(idDonante);
    }

    @Override
    public List<Donante> buscar(String texto, int limite) {
        // Número con o sin puntos, guiones o espacios: se busca por contención en el DNI/CUIT.
        // Desde 3 dígitos: con menos coincidiría casi toda la tabla
        String digitos = texto.replaceAll("[.\\-\\s]", "");
        if (digitos.matches("\\d{3,18}")) {
            return springDataRepository.buscarPorDocumento(digitos, PageRequest.of(0, limite));
        }
        // Texto: "valen rí" -> "+valen* +rí*" (cada palabra tiene que ser el comienzo de una palabra del nombre)
        String palabras = Arrays.stream(texto.replaceAll("[^\\p{L}\\p{N}\\s]", " ").trim().split("\\s+"))
                // Las palabras de menos de 3 letras (de, la, en...) no están en el índice: si se exigen, no encuentra nada
                .filter(p -> p.length() >= 3)
                .map(p -> "+" + p + "*")
                .collect(Collectors.joining(" "));
        if (palabras.isEmpty()) return List.of();
        return springDataRepository.buscarPorPalabras(palabras, PageRequest.of(0, limite));
    }
}