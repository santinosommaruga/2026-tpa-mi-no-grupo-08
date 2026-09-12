package ar.edu.utn.frba.ddsi.donaciones.models.entities.representante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Representante {
  private Long id;
  private Long idRepresentado;
  private TipoRepresentado tipoRepresentado;
  private String nombre;
  private Contacto[] contactos;
}