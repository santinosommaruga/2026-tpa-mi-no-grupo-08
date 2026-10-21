package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.DonanteRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class DonanteRepositoryImplJPA implements DonanteRepository {

    private final DonanteRepositorySpringData springDataRepository;

    @Override
    public List<Donante> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return springDataRepository.findAllByRangoFechas(fechaInicio, fechaFin);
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
}