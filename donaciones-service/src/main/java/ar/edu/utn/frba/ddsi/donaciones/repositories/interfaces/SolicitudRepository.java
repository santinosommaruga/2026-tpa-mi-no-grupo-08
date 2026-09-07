package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;

import java.util.List;

public interface SolicitudRepository{
    List<Solicitud> findAll();
    List<Solicitud> findByID(List<Long> ids);
    Solicitud findByID(Long id);
    Solicitud save(Solicitud entidad);
    void delete(Long id);
    List<Long> findByIdEntidadBeneficiaria(Long idEntidadBeneficiaria);
}