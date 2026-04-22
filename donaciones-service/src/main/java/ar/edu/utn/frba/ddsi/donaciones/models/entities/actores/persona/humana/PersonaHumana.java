package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Persona;
import lombok.Data;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class PersonaHumana implements Persona {
  private String nombreCompleto;
  private Integer edad;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;
  private Set<Contacto> contactos;

  public PersonaHumana(String nombreCompleto, Long numeroDocumento, List<Contacto> contactos) {
    this.nombreCompleto = nombreCompleto;
    this.numeroDocumento = numeroDocumento;
    this.contactos = new HashSet<>(contactos);
  }

  public PersonaHumana(String nombre, String apellido, Integer edad, Long numeroDocumento, Character genero, String direccion) {
    this.nombreCompleto = (nombre + apellido).replace("  ", " ");
    this.edad = edad;
    this.numeroDocumento = numeroDocumento;
    this.genero = genero;
    this.direccion = direccion;
    this.contactos = new HashSet<>();
  }

  @Override
  public Set<Contacto> contactar(){
    // TODO: Error, esto esta devolviendo un set con un contacto. Puede que tenga mas de un preferido?
    /*for(Contacto contacto : contactos){
      if(contacto.getEsPreferido()){
        return Set.of(contacto);
      }
    }
    Contacto cualquiera = obtenerCualquieraSet();
    if (cualquiera != null) {
      return Set.of(cualquiera);
    }*/

    // Si la persona no tiene ningún contacto cargado, devolvemos un Set vacío
    return new HashSet<>();
  }

  private Contacto obtenerCualquieraSet(){
    if(contactos.isEmpty()){
      return null;
    }
    return contactos.iterator().next();
  }

  public Set<Contacto> agregarContactos(Contacto... nuevosContactos){
    this.contactos.addAll(java.util.Arrays.asList(nuevosContactos));
    return this.contactos;
  }
}
