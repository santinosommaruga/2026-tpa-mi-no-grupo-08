package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
public class PersonaHumana extends Donante {
  private LocalDate fechaDeNacimiento;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;

  public PersonaHumana(String nombre, Long numeroDocumento, Contacto[] contactos) {
    this.nombre = nombre;
    this.numeroDocumento = numeroDocumento;
    this.mediosDeContacto = contactos;
  }

  public PersonaHumana(String nombre, String apellido, LocalDate fechaDeNacimiento, Long numeroDocumento, Character genero, String direccion, Contacto[] contactos) {
    this.nombre = (nombre + " " + apellido).trim();
    this.fechaDeNacimiento = fechaDeNacimiento;
    this.numeroDocumento = numeroDocumento;
    this.genero = genero;
    this.direccion = direccion;
    this.mediosDeContacto = contactos;
  }
  @Override
  public List<Contacto> contactar() {
    List<Contacto> preferidos = Arrays.stream(this.mediosDeContacto).filter(Contacto::isPreferido).toList();
    return preferidos.isEmpty() ? Arrays.stream(this.mediosDeContacto).toList() : preferidos;
  }
}