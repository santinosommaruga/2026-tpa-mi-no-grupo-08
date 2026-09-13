package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;

import java.util.List;

public interface RepresentanteRepository{
    List<Representante> findAll();

    List<Representante> findByID(List<Long> idsRepresentantes);
    Representante findByID(Long idRepresentante);

    List<Representante> findByDonante(Long idDonante);
    List<Representante> findByEntidadBeneficiaria(Long idEntidadBeneficiaria);

    Representante save(Representante entidad);

    void delete(Long idRepresentante);
}
