package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.variables;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;

public class VariableCoberturaDeVolumen {
  private static final double SCORE_MINIMO_POR_DEFECTO = 0.0;
  private static final double SCORE_MAXIMO_PERFECTO = 1.0;

  /**
   * Evalúa la variable dinámica Eta2 (Cobertura de Volumen) calculando el ratio
   * entre la cantidad donada disponible y la cantidad requerida por la necesidad.
   */
  public static double calcular(DonacionSegmentada donacion, Necesidad necesidad) {
    double cantidadDonada = donacion.getCantidad();
    double cantidadRequerida = necesidad.getCantidad();

    // Validación de seguridad para evitar divisiones por cero o datos inconsistentes
    if (cantidadRequerida <= 0 || cantidadDonada <= 0) {
      return SCORE_MINIMO_POR_DEFECTO;
    }

    // 1. Calculo el Ratio (R = CantDonada / CantRequerida)
    double ratioCobertura = cantidadDonada / cantidadRequerida;

    // 2. Aplico la lógica según el enunciado
    if (ratioCobertura <= SCORE_MAXIMO_PERFECTO) {
      // Caso R <= 1: El score es directamente el ratio (Escasez o Match justo)
      return ratioCobertura;
    } else {
      // Caso R > 1: Penaliza el desperdicio invirtiendo el ratio (Exceso de stock)
      return SCORE_MAXIMO_PERFECTO / ratioCobertura;
    }
  }
}
