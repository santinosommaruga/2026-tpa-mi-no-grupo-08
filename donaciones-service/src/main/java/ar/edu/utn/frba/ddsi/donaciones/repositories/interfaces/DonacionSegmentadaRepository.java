package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface DonacionSegmentadaRepository {

    List<DonacionSegmentada> findAll(LocalDate fechaInicio, LocalDate fechaFin);

    DonacionSegmentada findByID(Long idDonacionSegmentada);

    List<DonacionSegmentada> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);
    List<DonacionSegmentada>  findBySubcategoria(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);
    List<DonacionSegmentada>  findByDonacion(Long id);
    List<DonacionSegmentada> findByBien(Long id, LocalDate fechaInicio, LocalDate fechaFin);

    List<DonacionSegmentada> findByEstado(String name, LocalDate fechaInicio, LocalDate fechaFin);
    List<DonacionSegmentada> findByEstadoEntrega(String name, LocalDate fechaInicio, LocalDate fechaFin);

    EstadoDonacionSegmentada actualizarEstado(EstadoDonacionSegmentada nuevoEstado);
    EstadoEntregaDonacionSegmentada actualizarEstadoEntrega(EstadoEntregaDonacionSegmentada nuevoEstado);

    DonacionSegmentada save(DonacionSegmentada donacionSegmentada);

    void delete(Long idDonacionSegmentada);

}
