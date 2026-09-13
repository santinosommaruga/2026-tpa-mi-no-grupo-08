package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class EntregaResultante {
  private EntidadBeneficiaria entidadResultante;
  private LocalDate fechaEntrega;
}
