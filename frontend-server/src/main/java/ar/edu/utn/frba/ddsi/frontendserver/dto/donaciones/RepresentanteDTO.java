package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public record RepresentanteDTO(
    Long idRepresentante,
    String nombre,
    String tipoContactoPreferido,
    String telefono,
    String mail,
    String whatsapp
) {}