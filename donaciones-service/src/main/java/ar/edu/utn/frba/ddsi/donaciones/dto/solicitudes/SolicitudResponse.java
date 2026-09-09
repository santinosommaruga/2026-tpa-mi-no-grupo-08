package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial.HistorialEstadoSolicitudResponse;

import java.time.LocalDate;
import java.util.List;

// Esto seria la respuesta ante un GET, POST o PATCH de una Solicitud
public record SolicitudResponse(
    Long id,
    LocalDate fechaRegistro,
    String tipoSolicitud,
    Long idEntidadBeneficiaria,
    String estado,
    String plazo,
    List<HistorialEstadoSolicitudResponse> historialEstados
) {}
