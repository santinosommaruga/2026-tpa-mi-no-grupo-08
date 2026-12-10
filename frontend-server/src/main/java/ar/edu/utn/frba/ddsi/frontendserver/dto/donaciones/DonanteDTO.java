package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteDTO(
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
        List<RepresentanteDTO> representantes
) {}
