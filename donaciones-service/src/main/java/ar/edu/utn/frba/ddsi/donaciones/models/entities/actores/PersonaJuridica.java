package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import lombok.Data;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Data
public class PersonaJuridica implements Persona{
  private String razonSocial;
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<PersonaHumana> representantes;
  private Set<Contacto> contactos;

  public PersonaJuridica(String razonSocial, long cuil, TipoJuridico tipo, String rubro) {
    this.razonSocial = razonSocial;
    this.cuil = cuil;
    this.tipo = tipo;
    this.rubro = rubro;

    this.representantes = new HashSet<>();
    this.contactos = new HashSet<>();
  }

  @Override
  public Set<Contacto> contactar() {
    return representantes.stream()
            .flatMap(rep -> rep.contactar().stream())
            .collect(Collectors.toSet());
  }

  public Set<Contacto> agregarContactos(Contacto... nuevosContactos){
    this.contactos.addAll(java.util.Arrays.asList(nuevosContactos));
    return this.contactos;
  }

  public Set<PersonaHumana> agregarRepresentantes(PersonaHumana... nuevosRepresentantes){
    this.representantes.addAll(java.util.Arrays.asList(nuevosRepresentantes));
    return this.representantes;
  }



}