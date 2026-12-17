package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;

import java.time.LocalDate;
import java.util.List;

public interface DonanteRepository {

    List<Donante> findAll(LocalDate fechaInicio, LocalDate fechaFin);
    List<Donante> searchByName(String search, int maxResults);

    Donante findByID(Long idDonante);
    List<Donante> findByID(List<Long> idsDonantes);

    List<Donante> findByTipo(TipoDonante tipo);
    List<Donante> findByTipoJuridico(TipoJuridico tipoJuridico);

    Donante findByDocumentoOCuil(Long documentoOCuil);

    Donante save(Donante entidad);
    List<Donante> saveAll(List<Donante> donantes);

    void delete(Long idDonante);

    List<Donante> buscar(String texto, int limite);
    }
