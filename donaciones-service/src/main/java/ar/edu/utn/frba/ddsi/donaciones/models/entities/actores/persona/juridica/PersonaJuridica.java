package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.utils.Utils;
import lombok.Data;

import java.util.*;

@Data
public class PersonaJuridica extends Donante {
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<Representante> representantes = new HashSet<>();

  public PersonaJuridica(Long id, String nombre, long cuil, TipoJuridico tipo, String rubro, Contacto[] contactos, Set<Representante> representantes) {
    this.id = id;
    this.nombre = nombre;
    this.cuil = cuil;
    this.tipo = tipo;
    this.rubro = rubro;
    this.mediosDeContacto = contactos;
    this.representantes = representantes;
  }
}