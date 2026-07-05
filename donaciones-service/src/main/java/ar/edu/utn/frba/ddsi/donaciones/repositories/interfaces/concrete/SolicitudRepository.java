package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;

import java.util.List;

public interface SolicitudRepository extends GenericRepository<SolicitudNecesidad> {
    List<Long> findByIdEntidadBeneficiaria(Long idEntidadBeneficiaria);
}