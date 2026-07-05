package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Contacto {
  private String valor;
  private TipoContacto tipo;
  private boolean preferido;
}
