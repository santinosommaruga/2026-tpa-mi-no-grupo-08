package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public record SolicitudNecesidadDTO(
    Long idEntidadBeneficiaria,
    String tipoSolicitud,
    String plazo
) {}