package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

// Esto seria para un GET, PATCH o POST de una Solicitud
public record SolicitudRequest(
    Long id,
    String tipoSolicitud,
    Long idEntidadBeneficiaria,
    String estado,
    String plazo
){}
