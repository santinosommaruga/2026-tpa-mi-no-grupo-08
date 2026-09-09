package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial.HistorialEstadoSolicitudRequest;

import java.time.LocalDate;
import java.util.List;

// Esto seria para un GET, PATCH o POST de una Solicitud
public record SolicitudRequest(
    Long id,
    LocalDate fechaRegistro,
    String tipoSolicitud,
    Long idEntidadBeneficiaria,
    String estado,
    String plazo,
    List<HistorialEstadoSolicitudRequest> historialEstados
){}
