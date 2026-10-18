package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Camión de la flota; ocupado si tiene una ruta planificada o en curso
public record CamionVistaDTO(CamionDTO camion, boolean ocupado) {
}
