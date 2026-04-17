package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Getter;

@Getter
public class Contacto {
  private String contacto;
  private Boolean esPreferido;
  private TipoContacto tipoContacto;

  // Generar construsctor
}
