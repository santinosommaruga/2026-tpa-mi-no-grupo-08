package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import lombok.Data;

import java.util.*;

@Data
public class PersonaJuridica extends Donante {
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<Representante> representantes = new HashSet<>();

  public PersonaJuridica(String nombre, long cuil, TipoJuridico tipo, Contacto[] contactos) {
    this.nombre = nombre;
    this.cuil = cuil;
    this.tipo = tipo;
    this.mediosDeContacto = contactos;
  }

  public PersonaJuridica(String nombre, long cuil, TipoJuridico tipo, String rubro, Contacto[] contactos) {
    this.nombre = nombre;
    this.cuil = cuil;
    this.tipo = tipo;
    this.rubro = rubro;
    this.mediosDeContacto = contactos;
  }
  public PersonaJuridica(Long id, String nombre, long cuil, TipoJuridico tipo, String rubro, Contacto[] contactos, Set<Representante> representantes) {
    this.id = id;
    this.nombre = nombre;
    this.cuil = cuil;
    this.tipo = tipo;
    this.rubro = rubro;
    this.mediosDeContacto = contactos;
    this.representantes = representantes;
  }

  @Override
  public List<Contacto> contactar() {
      List<Contacto> preferidos = Arrays.stream(this.mediosDeContacto).filter(Contacto::isPreferido).toList();
      List<Contacto> contactosTotal = new ArrayList<>(preferidos.isEmpty() ? Arrays.stream(this.mediosDeContacto).toList() : preferidos);
    this.representantes.forEach(r -> contactosTotal.addAll(Arrays.asList(r.getContactos())));
    return contactosTotal;
  }
  public void actualizar(UpdateDonanteJuridicoRequest request, TipoJuridico tipoJuridico, Contacto[] contactos, Set<Representante> representantes) {
    this.nombre = request.nombre();
    this.cuil = Long.parseLong(request.cuil().replace(".", "").replace("-",""));
    this.tipo = tipoJuridico;
    this.rubro = request.rubro();
    this.mediosDeContacto = contactos;
    this.representantes = representantes;
  }

}