package ar.edu.utn.frba.ddsi.donaciones.dto.donante;

import java.time.LocalDate;

public record DonanteHumanoRequest(
    String nombre,
    LocalDate fechaDeNacimiento,
    String numeroDocumento,
    Character genero,
    String direccion,
    String tipoContactoPreferido,
    String telefono,
    String mail,
    String whatsapp
) implements DonanteRequest{}
