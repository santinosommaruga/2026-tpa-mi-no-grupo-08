package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;

import java.util.List;
import java.util.Set;

public interface Persona {
  public List<Contacto> contactar();

  // // Metodos que faltarian para que funcione Repositorio Donante
  //  public Long getIdentificador();
  //  public String getNombre();
}
