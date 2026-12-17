package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.PropuestaAsignacionRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class PropuestaAsignacionRepositoryImplJPA implements PropuestaAsignacionRepository {

    private final PropuestaAsignacionRepositorySpringData springDataRepository;

    @Override
    public List<PropuestaAsignacion> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public PropuestaAsignacion findById(Long idPropuesta) {
        return springDataRepository.findById(idPropuesta).orElse(null);
    }

    @Override
    public List<PropuestaAsignacion> findById(List<Long> idsPropuestas) {
        if (idsPropuestas == null || idsPropuestas.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsPropuestas);
    }

    @Override
    public List<PropuestaAsignacion> findByDonacion(Long idDonacion) {
        return springDataRepository.findByDonacionId(idDonacion);
    }

    @Override
    public List<PropuestaAsignacion> findByNecesidad(Long idNecesidad) {
        return springDataRepository.findByNecesidadId(idNecesidad);
    }

    @Override
    public List<PropuestaAsignacion> findByVigenteTrue() {
        return springDataRepository.findByVigenteTrue();
    }

    @Override
    public PropuestaAsignacion save(PropuestaAsignacion propuesta) {
        return springDataRepository.save(propuesta);
    }

    @Override
    public List<PropuestaAsignacion> saveAll(List<PropuestaAsignacion> propuestas) {
        return springDataRepository.saveAll(propuestas);
    }

    @Override
    public void delete(Long idPropuesta) {
        springDataRepository.deleteById(idPropuesta);
    }

    @Override
    public PropuestaAsignacion findByDonacionAsignada(Long idDonacionSegmentada) {
        return springDataRepository.findFirstByDonacionIdAndAsignadaTrueOrderByIdDesc(idDonacionSegmentada).orElse(null);
    }

    @Override
    public List<PropuestaAsignacion> findVigentesByDonaciones(List<Long> idsDonaciones) {
        if (idsDonaciones == null || idsDonaciones.isEmpty()) return List.of();
        return springDataRepository.findByVigenteTrueAndDonacionIdIn(idsDonaciones);
    }
}
