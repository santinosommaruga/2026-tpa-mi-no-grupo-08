package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;

import java.time.LocalDate;
import java.util.List;

public interface DonacionSegmentadaRepository {

    List<DonacionSegmentada> findAll(LocalDate fechaInicio, LocalDate fechaFin);

    DonacionSegmentada findByID(Long idDonacionSegmentada);
    List<DonacionSegmentada> findByID(List<Long> idsDonacionesSegmentadas);

    List<DonacionSegmentada> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);
    List<DonacionSegmentada>  findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);
    List<DonacionSegmentada>  findByDonacion(Long idDonacion);
    List<DonacionSegmentada> findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin);

    List<DonacionSegmentada> findByEstado(TipoEstadoDonacion estado, LocalDate fechaInicio, LocalDate fechaFin);
    List<DonacionSegmentada> findByEstadoEntrega(TipoEstadoDonacion estado, LocalDate fechaInicio, LocalDate fechaFin);
    List<DonacionSegmentada> findDestacadas(TipoEstadoDonacion estado, LocalDate desde, int limite);
    List<DonacionSegmentada> findByTipoEstadoDonacion(TipoEstadoDonacion estado);

    // Paginado (pagina base 0), de la más antigua a la más nueva. MySQL ordena y limita: solo viajan esas filas
    List<DonacionSegmentada> findByTipoEstadoDonacion(TipoEstadoDonacion estado, int pagina, int tamanio);
    long countByTipoEstadoDonacion(TipoEstadoDonacion estado);

    EstadoDonacionSegmentada actualizarEstado(EstadoDonacionSegmentada nuevoEstado);
    EstadoEntregaDonacionSegmentada actualizarEstadoEntrega(EstadoEntregaDonacionSegmentada nuevoEstado);

    DonacionSegmentada save(DonacionSegmentada donacionSegmentada);

    void delete(Long idDonacionSegmentada);

}
