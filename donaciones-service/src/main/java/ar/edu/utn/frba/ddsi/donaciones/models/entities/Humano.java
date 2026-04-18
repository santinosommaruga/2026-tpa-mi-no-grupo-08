package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Humano implements Persona{
  private String nombre;
  private String apellido;
  private Integer edad;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;
  private Set<Contacto> contactos;

  public Humano(String nombre, String apellido, Integer edad, Long numeroDocumento, Character genero, String direccion) {
    this.nombre = nombre;
    this.apellido = apellido;
    this.edad = edad;
    this.numeroDocumento = numeroDocumento;
    this.genero = genero;
    this.direccion = direccion;

    Set<Contacto> contactos = new HashSet<>();
  }

  @Override
  public Contacto contactar(){
    for(Contacto contacto : contactos){
      if(contacto.getEsPreferido()){
        return contacto;
      }
    }
    return obtenerCualquieraSet();
  }

  private Contacto obtenerCualquieraSet(){
    if(contactos.isEmpty()){
      return null;
    }
    return contactos.iterator().next();
  }
}
