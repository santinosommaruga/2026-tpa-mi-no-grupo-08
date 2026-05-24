package ar.edu.utn.frba.ddsi.donaciones.dto.donante.create;

public record CreateDonanteJuridicoRequest(
        Long id,
        String nombre,
        Long cuil,
        String tipoJuridico,
        String rubro,
        String telefono,
        String mail,
        String whatsapp
) implements CreateDonanteRequest {}
