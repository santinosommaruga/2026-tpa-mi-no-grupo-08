package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class Donante {
  private Long id;
  private String nombre;
  private List<Contacto> contactos;
}