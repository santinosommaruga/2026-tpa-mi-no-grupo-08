package ar.edu.utn.frba.ddsi.frontendserver.dto;

// Usuario logueado. idDonante / idEntidadBeneficiaria vienen del token (null si no tiene)
public record UsuarioActualDTO(
        String nombre,
        String iniciales,
        String rol,
        Long idDonante,
        Long idEntidadBeneficiaria,
        Long idRepartidor
) {
}
