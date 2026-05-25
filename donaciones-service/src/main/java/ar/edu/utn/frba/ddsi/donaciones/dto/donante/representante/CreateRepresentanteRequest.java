package ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante;

public record CreateRepresentanteRequest(
        Long id,
        String nombre,
        String tipoContactoPreferido,
        String telefono,
        String mail,
        String whatsapp
) {}