package ar.edu.utn.frba.ddsi.donaciones.dto.representantes;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RepresentanteRequest {
    Long idRepresentante;
    Long idRepresentado;
    String tipoRepresentado;
    String tipoContactoPreferido;
    String nombre;
    String telefono;
    String mail;
    String whatsapp;
}