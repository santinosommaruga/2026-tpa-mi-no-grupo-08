package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Indicadores de logística para el dashboard de administración
public record ResumenLogisticaDTO(
        int camionesDisponibles,
        int camionesEnRuta,
        int entregasPendientes,
        int entregasPendientesSinRuta,
        int entregasRealizadasEsteMes
) {
}
