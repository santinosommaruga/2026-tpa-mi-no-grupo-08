package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;

public interface PropuestaAsignacionRepository {
  PropuestaAsignacion save(PropuestaAsignacion propuesta);
  PropuestaAsignacion findById(Long id);
}
