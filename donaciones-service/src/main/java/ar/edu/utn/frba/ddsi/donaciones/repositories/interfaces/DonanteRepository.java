package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;

import java.time.LocalDate;
import java.util.List;

public interface DonanteRepository{

    List<Donante> findAll(LocalDate fechaInicio, LocalDate fechaFin);

    Donante findByID(Long idDonante);
    List<Donante> findByID(List<Long> idsDonantes);

    List<Donante> findByTipo(String tipo);
    List<Donante> findByTipoJuridico(String tipoJuridico);

    Donante save(Donante entidad);
    List<Donante> saveAll(List<Donante> donantes);

    void delete(Long idDonante);

}
