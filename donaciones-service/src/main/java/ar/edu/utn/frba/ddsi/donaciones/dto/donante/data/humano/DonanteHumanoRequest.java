package ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.humano;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;

import java.time.LocalDate;

public record DonanteHumanoRequest(
    Long idDonante,
    String nombre,
    LocalDate fechaDeNacimiento,
    String numeroDocumento,
    Character genero,
    String direccion,
    String tipoContactoPreferido,
    String telefono,
    String mail,
    String whatsapp
) implements DonanteRequest {}
