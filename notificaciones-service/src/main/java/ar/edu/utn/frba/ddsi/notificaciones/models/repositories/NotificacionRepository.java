package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
  List<Notificacion> findByDestinatario(String destinatario);

  // Para reintentar un envío: trae la notificación con su historial cargado, porque el reintento le agrega
  // eventos y fuera de una transacción el historial (lazy) no se puede inicializar
  @Query("SELECT n FROM Notificacion n LEFT JOIN FETCH n.historial WHERE n.id = :id")
  Optional<Notificacion> buscarConHistorial(@Param("id") Long id);
}