package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Cantidad de entregas por estado para los dashboards; enCamino es la primera en traslado (o null)
public record ResumenEntregasDTO(
        long asignadas,
        long enTraslado,
        long entregadas,
        long noRecibidas,
        EntregaDTO enCamino
) {
}
