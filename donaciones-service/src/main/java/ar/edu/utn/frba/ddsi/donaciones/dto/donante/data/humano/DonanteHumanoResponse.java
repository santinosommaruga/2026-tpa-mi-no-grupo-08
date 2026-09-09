package ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.humano;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;

import java.time.LocalDate;

public record DonanteHumanoResponse(
    Long idDonante,
    String nombre,
    LocalDate fechaDeNacimiento,
    Long numeroDocumento,
    Character genero,
    String direccion,
    String telefono,
    String mail,
    String whatsapp
)
implements DonanteResponse {}
