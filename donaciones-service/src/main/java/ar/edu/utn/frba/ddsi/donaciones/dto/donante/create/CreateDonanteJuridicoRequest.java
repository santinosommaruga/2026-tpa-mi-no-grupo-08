package ar.edu.utn.frba.ddsi.donaciones.dto.donante.create;

import java.util.List;

public record CreateDonanteJuridicoRequest(
        Long id,
        String nombre,
        Long cuil,
        String tipoJuridico,
        String rubro,
        String tipoContactoPreferido,
        String telefono,
        String mail,
        String whatsapp,
        List<Long> idsRepresentantes
){}
