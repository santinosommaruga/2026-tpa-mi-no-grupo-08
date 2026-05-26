package ar.edu.utn.frba.ddsi.donaciones.dto.donante.update;

import java.util.List;

public record UpdateDonanteJuridicoRequest(
        String nombre,
        String cuil,
        String tipoJuridico,
        String rubro,
        String tipoContactoPreferido,
        String telefono,
        String mail,
        String whatsapp,
        List<Long> representantes
) {
}
