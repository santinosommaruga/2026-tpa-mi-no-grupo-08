package ar.edu.utn.frba.ddsi.donaciones.dto.donante;

import java.time.LocalDate;

public record DonanteHumanoResponse
(
    Long id,
    String nombre,
    LocalDate fechaDeNacimiento,
    Long numeroDocumento,
    Character genero,
    String direccion,
    String telefono,
    String mail,
    String whatsapp
)
implements DonanteResponse{}
