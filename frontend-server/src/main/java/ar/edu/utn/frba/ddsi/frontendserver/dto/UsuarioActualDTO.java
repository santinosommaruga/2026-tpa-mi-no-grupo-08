package ar.edu.utn.frba.ddsi.frontendserver.dto;

// Datos de la persona logueada que muestran la topbar y los paneles
public record UsuarioActualDTO(
        String nombre,
        String iniciales,
        String rol
) {
}
