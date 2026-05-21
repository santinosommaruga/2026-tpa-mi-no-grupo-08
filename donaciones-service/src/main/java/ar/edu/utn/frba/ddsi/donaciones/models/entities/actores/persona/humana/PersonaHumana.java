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
public class PersonaHumana implements Donante {
  private String nombreCompleto;
  private LocalDate fechaDeNacimiento;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;
  private List<Contacto> mediosDeContacto = new ArrayList<>();
  private List<Donacion> donaciones = new ArrayList<>();

  public PersonaHumana(String nombreCompleto, Long numeroDocumento, List<Contacto> contactos) {
    this.nombreCompleto = nombreCompleto;
    this.numeroDocumento = numeroDocumento;
    this.mediosDeContacto = contactos;
  }

  public PersonaHumana(String nombre, String apellido, LocalDate fechaDeNacimiento, Long numeroDocumento, Character genero, String direccion, List<Contacto> contactos) {
    this.nombreCompleto = (nombre + " " + apellido).trim();
    this.fechaDeNacimiento = fechaDeNacimiento;
    this.numeroDocumento = numeroDocumento;
    this.genero = genero;
    this.direccion = direccion;
    this.mediosDeContacto = contactos;
  }

  public List<Contacto> contactar() {
    List<Contacto> preferidos = this.mediosDeContacto.stream()
        .filter(Contacto::isPreferido)
        .toList();
    return preferidos.isEmpty() ? this.mediosDeContacto : preferidos;
  }

  public void agregarContactos(Contacto... contactos) {
    this.mediosDeContacto.addAll(Arrays.asList(contactos));
  }

  public void removerContactos(TipoContactoEnum... tipos) {
    this.mediosDeContacto.removeIf(c -> Arrays.asList(tipos).contains(c.getTipoContactoEnum()));
  }
}