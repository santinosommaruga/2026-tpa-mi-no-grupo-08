package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes;

import java.time.LocalDate;

public enum TipoPlazoSolicitud {
  INMEDIATO,
  SEMANAL,
  QUINCENAL,
  MENSUAL,
  BIMESTRAL,
  TRIMESTRAL,
  SEMESTRAL,
  ANUAL;

  public LocalDate siguienteInicio(LocalDate inicio) {
    return switch (this) {
      case INMEDIATO -> null;
      case SEMANAL -> inicio.plusWeeks(1);
      case QUINCENAL -> inicio.plusDays(15);
      case MENSUAL -> inicio.plusMonths(1);
      case BIMESTRAL -> inicio.plusMonths(2);
      case TRIMESTRAL -> inicio.plusMonths(3);
      case SEMESTRAL -> inicio.plusMonths(6);
      case ANUAL -> inicio.plusYears(1);
    };
  }
}