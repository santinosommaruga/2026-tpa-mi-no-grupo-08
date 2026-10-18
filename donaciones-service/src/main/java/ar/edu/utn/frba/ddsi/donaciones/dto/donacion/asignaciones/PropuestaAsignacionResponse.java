package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;

public record PropuestaAsignacionResponse(
    Long id,
    Long idDonacion,
    Long idNecesidad,
    Double score,
    String nombreAlgoritmo,
    boolean coincideConTodos
) {
  public static PropuestaAsignacionResponse fromEntity(PropuestaAsignacion entity) {
    return new PropuestaAsignacionResponse(
        entity.getId(),
        entity.getDonacion() != null ? entity.getDonacion().getId() : null,
        entity.getNecesidad() != null ? entity.getNecesidad().getId() : null,
        entity.getScore(),
        entity.getNombreAlgoritmo(),
        entity.isCoincideConTodos()
    );
  }
}
