package ar.edu.utn.frba.ddsi.donaciones.dto.representante;

public record RepresentanteRequest(
    Long idRepresentante,
    String tipoContactoPreferido,
    String nombre,
    String telefono,
    String mail,
    String whatsapp
) {}