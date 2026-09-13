package ar.edu.utn.frba.ddsi.donaciones.dto.representantes;

public record RepresentanteResponse(
    Long idRepresentante,
    Long idRepresentado,
    String tipoRepresentado,
    String tipoContactoPreferido,
    String nombre,
    String telefono,
    String mail,
    String whatsapp
) {
}
