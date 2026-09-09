package ar.edu.utn.frba.ddsi.donaciones.dto.representante;

public record RepresentanteResponse(
    Long idRepresentante,
    String tipoContactoPreferido,
    String nombre,
    String telefono,
    String mail,
    String whatsapp
) {
}
