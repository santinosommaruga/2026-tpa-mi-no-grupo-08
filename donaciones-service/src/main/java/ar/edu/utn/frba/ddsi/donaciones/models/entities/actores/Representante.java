package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import lombok.Data;

@Data
public class Representante {
  private Long id;
  private String nombre;
  private Contacto[] contactos;
  public Representante(String nombre, Contacto[] contactos) {
    this.nombre = nombre;
    this.contactos = contactos;
  }
}