package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class PersonaHumana implements Persona {
  private String nombre;
  private String apellido;
  private Integer edad;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;
  private Set<Contacto> contactos;

  public PersonaHumana(String nombre, String apellido, Integer edad, Long numeroDocumento, Character genero, String direccion) {
    this.nombre = nombre;
    this.apellido = apellido;
    this.edad = edad;
    this.numeroDocumento = numeroDocumento;
    this.genero = genero;
    this.direccion = direccion;

    this.contactos = new HashSet<>();
  }

  @Override
  public Set<Contacto> contactar(){
    for(Contacto contacto : contactos){
      if(contacto.getEsPreferido()){
        return Set.of(contacto);
      }
    }
    Contacto cualquiera = obtenerCualquieraSet();
    if (cualquiera != null) {
      return Set.of(cualquiera);
    }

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
