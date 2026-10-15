package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Camión para mostrar en la flota: ocupado = tiene una ruta planificada o en curso
public record CamionVistaDTO(CamionDTO camion, boolean ocupado) {
}
