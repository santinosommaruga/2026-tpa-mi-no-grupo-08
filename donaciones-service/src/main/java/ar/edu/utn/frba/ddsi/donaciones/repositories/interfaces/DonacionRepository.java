package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.time.LocalDate;
import java.util.List;

public interface DonacionRepository{
    List<Donacion> findAll(LocalDate fechaInicio, LocalDate fechaFin);

    Donacion findByID(Long idDonacion);
    List<Donacion> findByID(List<Long> idsDonaciones);

    List<Donacion> findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin);
    List<Donacion> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);

    Donacion save(Donacion entidad);

    void delete(Long idDonacion);

}
