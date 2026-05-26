package ar.edu.utn.frba.ddsi.donaciones.dto.representante;

public record UpdateRepresentanteRequest
(
    String nombre,
    String tipoContactoPreferido,
    String telefono,
    String mail,
    String whatsapp
) {}
