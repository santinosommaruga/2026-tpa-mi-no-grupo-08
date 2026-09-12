package ar.edu.utn.frba.ddsi.donaciones.dto.donante;

import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentanteResponse;

import java.time.LocalDate;
import java.util.List;

/*
 * Esto lo pongo acá por si lo preguntan.
 * https://stackoverflow.com/questions/63605794/is-there-any-way-of-using-records-with-inheritance
 * Yo la verdad no estoy muy convencido, para mí este problema viene del dominio
 * Pero bueno, aún no se me han ocurrido alternativas.
 */
public record DonanteResponse(
        Long idDonante,
        String tipoDonante,
        String nombreORazonSocial,
        Long numeroDocumentoOCuil,
        String tipoJuridico,
        String rubro,
        LocalDate fechaRegistro,
        LocalDate fechaDeNacimiento,
        Character genero,
        String direccion,
        String tipoContactoPreferido,
        String telefono,
        String mail,
        String whatsapp,
        List<RepresentanteResponse> representantes
) {}
