package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import lombok.Data;

@Data
public class Contacto {
  private String contacto;
  private TipoContacto tipoContacto;
  private Boolean esPreferido;

  public Contacto(String contacto, Boolean esPreferido, TipoContacto tipoContacto) {
    this.contacto = contacto;
    this.esPreferido = esPreferido;
    this.tipoContacto = tipoContacto;
  }
}
