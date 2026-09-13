package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.DonacionRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class DonacionRepositoryImplJPA implements DonacionRepository {

    private final DonacionRepositorySpringData springDataRepository;

    @Override
    public List<Donacion> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findAllByRangoFechas(fechaInicio, fechaFin);
    }

    @Override
    public Donacion findByID(Long idDonacion) {
        return springDataRepository.findById(idDonacion).orElse(null);
    }

    @Override
    public List<Donacion> findByID(List<Long> idsDonaciones) {
        if (idsDonaciones == null || idsDonaciones.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsDonaciones);
    }

    @Override
    public List<Donacion> findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByBienIdAndRangoFechas(idBien, fechaInicio, fechaFin);
    }

    @Override
    public List<Donacion> findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findByDonanteIdAndRangoFechas(idDonante, fechaInicio, fechaFin);
    }

    @Override
    public Donacion save(Donacion entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public void delete(Long idDonacion) {
        springDataRepository.deleteById(idDonacion);
    }
}
