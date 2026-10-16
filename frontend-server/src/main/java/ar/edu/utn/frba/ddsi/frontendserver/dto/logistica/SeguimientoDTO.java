package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Entrega en traslado con la ruta del camión que la lleva, para las pantallas de seguimiento
public record SeguimientoDTO(EntregaDTO entrega, RutaDTO ruta) {
}
