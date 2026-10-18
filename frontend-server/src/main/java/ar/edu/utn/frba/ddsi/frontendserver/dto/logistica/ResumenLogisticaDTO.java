package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Números de logística para el dashboard del admin
public record ResumenLogisticaDTO(
        int camionesDisponibles,
        int camionesEnRuta,
        int entregasPendientes,
        int entregasPendientesSinRuta,
        int entregasRealizadasEsteMes
) {
}
