package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import lombok.Data;

@Data
public class Representante {
  private Long id;
  private Contacto contacto;
  public Representante(Contacto contacto) {
    this.contacto = contacto;
  }
}