package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;

import java.util.List;
import java.util.Set;

public interface Persona {
  List<Contacto> contactar();
  void agregarContactos(Contacto ... contactos);
  void removerContactos(TipoContactoEnum ... tiposContactos);
  // // Metodos que faltarian para que funcione Repositorio Donante
  //  public Long getIdentificador();
  //  public String getNombre();
}
