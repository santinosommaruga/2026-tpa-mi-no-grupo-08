package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.humana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class PersonaHumana{
  private Long id;
  private String nombre;
  private LocalDate fechaDeNacimiento;
  private Long numeroDocumento;
  private Character genero;
  private String direccion;
  private Contacto[] mediosDeContacto;
}