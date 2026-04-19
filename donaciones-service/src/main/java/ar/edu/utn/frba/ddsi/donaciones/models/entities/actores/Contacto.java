package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import lombok.Getter;

@Getter
public class Contacto {
  private String contacto;
  private Boolean esPreferido;
  private TipoContacto tipoContacto;

  public Contacto(String contacto, Boolean esPreferido, TipoContacto tipoContacto) {
    this.contacto = contacto;
    this.esPreferido = esPreferido;
    this.tipoContacto = tipoContacto;
  }
}
