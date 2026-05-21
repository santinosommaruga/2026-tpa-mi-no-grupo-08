package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import lombok.Data;

import java.util.*;

@Data
public class PersonaJuridica implements Donante {
  private String razonSocial;
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<Representante> representantes = new HashSet<>();
  private List<Contacto> mediosDeContacto = new ArrayList<>();
  private List<Donacion> donaciones = new ArrayList<>();

  public PersonaJuridica(String razonSocial, long cuil, TipoJuridico tipo, List<Contacto> contactos) {
    this.razonSocial = razonSocial;
    this.cuil = cuil;
    this.tipo = tipo;
    this.mediosDeContacto = contactos;
  }

  public PersonaJuridica(String razonSocial, long cuil, TipoJuridico tipo, String rubro, List<Contacto> contactos) {
    this.razonSocial = razonSocial;
    this.cuil = cuil;
    this.tipo = tipo;
    this.rubro = rubro;
    this.mediosDeContacto = contactos;
  }

  public List<Contacto> contactar() {
    List<Contacto> contactosTotal = new ArrayList<>();
    List<Contacto> preferidos = this.mediosDeContacto.stream()
        .filter(Contacto::isPreferido)
        .toList();
    contactosTotal.addAll(preferidos.isEmpty() ? this.mediosDeContacto : preferidos);
    this.representantes.forEach(r -> contactosTotal.add(r.getContacto()));
    return contactosTotal;
  }

  public void agregarContactos(Contacto... contactos) {
    this.mediosDeContacto.addAll(Arrays.asList(contactos));
  }

  public void removerContactos(TipoContactoEnum... tipos) {
    this.mediosDeContacto.removeIf(c -> Arrays.asList(tipos).contains(c.getTipoContactoEnum()));
  }

  public Set<Representante> agregarRepresentantes(Representante... nuevosRepresentantes) {
    this.representantes.addAll(Arrays.asList(nuevosRepresentantes));
    return this.representantes;
  }

  public void removerRepresentantes(Representante... representantes) {
    Arrays.stream(representantes).forEach(this.representantes::remove);
  }
}