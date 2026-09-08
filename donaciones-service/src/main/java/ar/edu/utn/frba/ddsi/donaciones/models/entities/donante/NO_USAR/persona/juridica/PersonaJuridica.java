package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.juridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.*;

@Data
@AllArgsConstructor
public class PersonaJuridica{
  private Long id;
  private String nombre;
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<Representante> representantes = new HashSet<>();
  private Contacto[] mediosDeContacto;
}