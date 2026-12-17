package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Camión de la flota; ocupado si tiene una ruta planificada o en curso, enRuta solo si el chofer ya la inició
public record CamionVistaDTO(CamionDTO camion, boolean ocupado, boolean enRuta) {
}
