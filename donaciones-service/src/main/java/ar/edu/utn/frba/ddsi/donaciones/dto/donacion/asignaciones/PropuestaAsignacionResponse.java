package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;

public record PropuestaAsignacionResponse(
    Long id,
    Long idDonacion,
    Long idNecesidad,
    String descripcionNecesidad,
    Integer cantidadNecesidad,
    String unidadNecesidad,
    String tipoSolicitud,
    String tipoPlazoSolicitud,
    Long idEntidadBeneficiaria,
    String nombreEntidadBeneficiaria,
    String direccionEntidadBeneficiaria,
    String telefonoEntidadBeneficiaria,
    Double score,
    String nombreAlgoritmo,
    boolean coincideConTodos
) {
  public static PropuestaAsignacionResponse fromEntity(PropuestaAsignacion entity) {
    Necesidad necesidad = entity.getNecesidad();
    Solicitud solicitud = necesidad != null ? necesidad.getSolicitud() : null;
    EntidadBeneficiaria entidad = solicitud != null ? solicitud.getEntidadSolicitante() : null;

    return new PropuestaAsignacionResponse(
        entity.getId(),
        entity.getDonacion() != null ? entity.getDonacion().getId() : null,
        necesidad != null ? necesidad.getId() : null,
        necesidad != null ? necesidad.getDescripcion() : null,
        necesidad != null ? necesidad.getCantidad() : null,
        necesidad != null && necesidad.getUnidad() != null ? necesidad.getUnidad().name() : null,
        solicitud != null && solicitud.getTipoSolicitud() != null ? solicitud.getTipoSolicitud().name() : null,
        solicitud != null && solicitud.getTipoPlazoSolicitud() != null ? solicitud.getTipoPlazoSolicitud().name() : null,
        entidad != null ? entidad.getId() : null,
        entidad != null ? entidad.getRazonSocial() : null,
        entidad != null ? entidad.getDireccion() : null,
        entidad != null ? entidad.getTelefono() : null,
        entity.getScore(),
        entity.getNombreAlgoritmo(),
        entity.isCoincideConTodos()
    );
  }
}
