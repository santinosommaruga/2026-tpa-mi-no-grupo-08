package ar.edu.utn.frba.ddsi.donaciones.dto.donante.update;

import java.time.LocalDate;

public record UpdateDonanteHumanoRequest
(
        String nombre,
        LocalDate fechaDeNacimiento,
        String numeroDocumento,
        Character genero,
        String direccion,
        String tipoContactoPreferido,
        String telefono,
        String mail,
        String whatsapp
) {}
