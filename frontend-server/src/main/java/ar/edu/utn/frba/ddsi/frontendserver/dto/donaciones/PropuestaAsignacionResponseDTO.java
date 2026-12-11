package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public record PropuestaAsignacionResponseDTO(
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
) {}
