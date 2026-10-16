package ar.edu.utn.frba.ddsi.frontendserver.dto;

// Datos de la persona logueada que muestran la topbar y los paneles.
// idDonante / idEntidadBeneficiaria: a qué donante o entidad corresponde el usuario (null si no está vinculado)
public record UsuarioActualDTO(
        String nombre,
        String iniciales,
        String rol,
        Long idDonante,
        Long idEntidadBeneficiaria
) {
}
