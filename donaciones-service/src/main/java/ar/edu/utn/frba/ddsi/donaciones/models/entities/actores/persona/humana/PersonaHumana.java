package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.MediosDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Persona;
import lombok.Data;

import java.util.List;

@Data
public class PersonaHumana implements Persona {
  private String nombreCompleto;
  private Integer edad;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;
  private MediosDeContacto mediosDeContacto;

  public PersonaHumana(String nombreCompleto, Long numeroDocumento, Contacto[] contactos) {
    this.nombreCompleto = nombreCompleto;
    this.numeroDocumento = numeroDocumento;
    this.mediosDeContacto = new MediosDeContacto(contactos);
  }

  public PersonaHumana(String nombre, String apellido, Integer edad, Long numeroDocumento, Character genero, String direccion, Contacto[] contactos) {
    this.nombreCompleto = (nombre + apellido).replace("  ", " ");
    this.edad = edad;
    this.numeroDocumento = numeroDocumento;
    this.genero = genero;
    this.direccion = direccion;
    this.mediosDeContacto = new MediosDeContacto(contactos);
  }

  @Override
  public List<Contacto> contactar(){
    return this.mediosDeContacto.contactar();
  }
  @Override
  public void agregarContactos(Contacto ... contactos) {
    this.mediosDeContacto.agregarContactos(contactos);
  }
  @Override
  public void removerContactos(TipoContactoEnum ... tiposContactos) {
    this.mediosDeContacto.removerContactos(tiposContactos);
  }

}
