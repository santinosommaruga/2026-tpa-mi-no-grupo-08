package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.variables;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;

import static ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoSolicitud.*;

public class VariableTipoNecesidad {
  private static final double SCORE_NECESIDAD_EXTRAORDINARIA = 1.0;
  private static final double SCORE_NECESIDAD_RECURRENTE = 0.5;
  private static final double SCORE_POR_DEFECTO = 0.0;

  /**
   * Evalúa la variable dinámica "tipo de necesidad" asignando un puntaje fijo
   * según la prioridad del tipo de necesidad (Extraordinaria vs Recurrente).
   */
  public static double calcular(Necesidad necesidad) {

    // Validación de seguridad por si la necesidad no tiene un tipo asignado

    return 0;

    /*
    TODO: No tengo el metodo este, creo que lo perdi.
    if (necesidad.getInformacion().getTipoSolicitud() == null) {
      return SCORE_POR_DEFECTO;
    }
    
    return switch (necesidad.getInformacion().getTipoSolicitud()) {
      case EXTRAORDINARIO -> SCORE_NECESIDAD_EXTRAORDINARIA;
      case RECURRENTE -> SCORE_NECESIDAD_RECURRENTE;
      default -> SCORE_POR_DEFECTO;
    };*/
  }
}
