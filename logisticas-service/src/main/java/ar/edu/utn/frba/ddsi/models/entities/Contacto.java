package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Contacto {
  private String valor;
  private TipoContacto tipo;
  private boolean preferido;
}
