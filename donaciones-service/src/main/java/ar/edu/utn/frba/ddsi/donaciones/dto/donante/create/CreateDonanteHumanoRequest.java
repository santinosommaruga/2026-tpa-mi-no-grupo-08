package ar.edu.utn.frba.ddsi.donaciones.dto.donante.create;

import java.time.LocalDate;

public record CreateDonanteHumanoRequest (
        Long id,
        String nombre,
        LocalDate fechaDeNacimiento,
        String numeroDocumento,
        Character genero,
        String direccion,
        String tipoContactoPreferido,
        String telefono,
        String mail,
        String whatsapp
){}
