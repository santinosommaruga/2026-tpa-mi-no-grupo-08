package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.utils.Utils;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PersonaHumana extends Donante {
  private LocalDate fechaDeNacimiento;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;

  public PersonaHumana(Long id, String nombreCompleto, LocalDate fechaDeNacimiento, Long numeroDocumento, Character genero, String direccion, Contacto[] contactos) {
    this.id = id;
    this.nombre = nombreCompleto;
    this.fechaDeNacimiento = fechaDeNacimiento;
    this.numeroDocumento = numeroDocumento;
    this.genero = genero;
    this.direccion = direccion;
    this.mediosDeContacto = contactos;
  }
}