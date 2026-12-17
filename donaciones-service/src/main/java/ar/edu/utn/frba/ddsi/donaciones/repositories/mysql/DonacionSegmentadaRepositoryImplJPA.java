package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.DonacionSegmentadaRepositorySpringData;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class DonacionSegmentadaRepositoryImplJPA implements DonacionSegmentadaRepository {

    private final DonacionSegmentadaRepositorySpringData springDataRepository;
    private final EntityManager entityManager;

    @Override
    public List<DonacionSegmentada> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findAllByRangoFechas(fechaInicio, fechaFin);
    }

    @Override
    public DonacionSegmentada findByID(Long idDonacionSegmentada) {
        return springDataRepository.findById(idDonacionSegmentada).orElse(null);
    }

    @Override
    public List<DonacionSegmentada> findByID(List<Long> idsDonacionesSegmentadas) {
        if (idsDonacionesSegmentadas == null || idsDonacionesSegmentadas.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsDonacionesSegmentadas);
    }

    @Override
    public List<DonacionSegmentada> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByDonanteIdAndRangoFechas(idDonante, fechaInicio, fechaFin);
    }

    @Override
    public List<DonacionSegmentada> findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findBySubcategoriaIdAndRangoFechas(idSubcategoria, fechaInicio, fechaFin);
    }

    @Override
    public List<DonacionSegmentada> findByDonacion(Long idDonacion) {
        return springDataRepository.findByDonacionId(idDonacion);
    }

    @Override
    public List<DonacionSegmentada> findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByBienIdAndRangoFechas(idBien, fechaInicio, fechaFin);
    }

    @Override
    public List<DonacionSegmentada> findByEstado(TipoEstadoDonacion estado, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByEstadoAndRangoFechas(estado, fechaInicio, fechaFin);
    }

    @Override
    public List<DonacionSegmentada> findByTipoEstadoDonacion(TipoEstadoDonacion estado) {
        return springDataRepository.findByEstadoAndRangoFechas(estado, null, null);
    }

    @Override
    public List<DonacionSegmentada> findByEstadoEntrega(TipoEstadoDonacion estado, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByEstadoEntregaAndRangoFechas(estado, fechaInicio, fechaFin);
    }

    @Override
    public List<DonacionSegmentada> findDestacadas(TipoEstadoDonacion estado, LocalDate desde, int limite) {
        return springDataRepository.findDestacadas(estado, desde, PageRequest.of(0, limite));
    }

    @Override
    public EstadoDonacionSegmentada actualizarEstado(EstadoDonacionSegmentada nuevoEstado) {
        return entityManager.merge(nuevoEstado);
    }

    @Override
    public EstadoEntregaDonacionSegmentada actualizarEstadoEntrega(EstadoEntregaDonacionSegmentada nuevoEstado) {
        return entityManager.merge(nuevoEstado);
    }

    @Override
    public DonacionSegmentada save(DonacionSegmentada donacionSegmentada) {
        return springDataRepository.save(donacionSegmentada);
    }

    @Override
    public void delete(Long idDonacionSegmentada) {
        springDataRepository.deleteById(idDonacionSegmentada);
    }

    @Override
    public List<DonacionSegmentada> findByTipoEstadoDonacion(TipoEstadoDonacion estado, int pagina, int tamanio) {
        return springDataRepository.findByEstadoOrdenadas(estado, PageRequest.of(pagina, tamanio));
    }

    @Override
    public long countByTipoEstadoDonacion(TipoEstadoDonacion estado) {
        return springDataRepository.countByEstadoActual(estado);
    }
}
