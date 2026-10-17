package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TemplateNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoNotificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TemplateNotificacionRepository extends JpaRepository<TemplateNotificacion, Long> {
  Optional<TemplateNotificacion> findByTipo(TipoNotificacion tipo);
}