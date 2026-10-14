package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoEstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;

import java.time.LocalDate;
import java.util.List;

public interface NecesidadRepository{
    List<Necesidad> findAll(LocalDate fechaInicio, LocalDate fechaFin);

    List<Necesidad> findByID(List<Long> ids);
    Necesidad findByID(Long idNecesidad);

    List<Necesidad> findBySolicitud(Long idSolicitud);
    List<Necesidad> findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);
    List<Necesidad> findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);

    List<Necesidad> findNecesidadesActivas();

    EstadoNecesidad actualizarEstado(EstadoNecesidad estadoNecesidad);

    Necesidad save(Necesidad entidad);

    void delete(Long idNecesidad);
}
