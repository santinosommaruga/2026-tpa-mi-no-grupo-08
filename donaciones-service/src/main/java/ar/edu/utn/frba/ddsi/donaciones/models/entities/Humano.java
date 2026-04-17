package ar.edu.utn.frba.ddsi.donaciones.models.entities;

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

  // Generar Constructor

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
