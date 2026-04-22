package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.MediosDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Persona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import lombok.Data;

import java.util.*;

@Data
public class PersonaJuridica implements Persona {
  private String razonSocial;
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<PersonaHumana> representantes;
  private MediosDeContacto mediosDeContacto;

  public PersonaJuridica(String razonSocial, long cuil, TipoJuridico tipo, Contacto[] mediosDeContacto) {
    this.razonSocial = razonSocial;
    this.cuil = cuil;
    this.tipo = tipo;
    this.mediosDeContacto = new MediosDeContacto(mediosDeContacto);
  }
  public PersonaJuridica(String razonSocial, long cuil, TipoJuridico tipo, String rubro, Contacto[] mediosDeContacto) {
    this.razonSocial = razonSocial;
    this.cuil = cuil;
    this.tipo = tipo;
    this.rubro = rubro;
    this.representantes = new HashSet<>();
    this.mediosDeContacto = new MediosDeContacto(mediosDeContacto);
  }
  @Override
  public List<Contacto> contactar() {
    List<Contacto> contactosPersonaJuridica = new ArrayList<>(this.mediosDeContacto.contactar());
    this.representantes.forEach(representante -> contactosPersonaJuridica.addAll(representante.contactar()));
    return contactosPersonaJuridica;
  }
  @Override
  public void agregarContactos(Contacto ... contactos) {
    this.mediosDeContacto.agregarContactos(contactos);
  }
  @Override
  public void removerContactos(TipoContactoEnum... tiposContactos) {
    this.mediosDeContacto.removerContactos(tiposContactos);
  }
  public Set<PersonaHumana> agregarRepresentantes(PersonaHumana... nuevosRepresentantes){
    this.representantes.addAll(java.util.Arrays.asList(nuevosRepresentantes));
    return this.representantes;
  }
  public void removerRepresentantes(PersonaHumana... representantes) {
    Arrays.stream(representantes).forEach(representante -> this.representantes.remove(representante));
  }
}