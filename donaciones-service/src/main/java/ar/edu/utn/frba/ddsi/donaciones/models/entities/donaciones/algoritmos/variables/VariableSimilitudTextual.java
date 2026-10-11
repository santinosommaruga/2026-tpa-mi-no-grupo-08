package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.variables;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import java.util.List;

public class VariableSimilitudTextual {

  private static final double SCORE_MINIMO_POR_DEFECTO = 0.0;
  private static final double SCORE_PERFECTO = 1.0;
  private static final int COSTO_SIN_CAMBIOS = 0;
  private static final int COSTO_SUSTITUCION = 1;
  private static final int OPERACION_EDICION = 1;

  /**
   * Evalúa la variable dinámica de similitud textual cruzando la descripción
   * de la necesidad contra todos los bienes de la donación, quedándose con el mejor resultado.
   */
  public static double calcular(DonacionSegmentada donacion, Necesidad necesidad) {
    String descripcionNecesidad = necesidad.getDescripcion();

    if (esTextoInvalido(descripcionNecesidad)) {
      return SCORE_MINIMO_POR_DEFECTO;
    }

    double maximoScoreEncontrado = SCORE_MINIMO_POR_DEFECTO;
    // TODO: Hay que hacer un refactor de DonacionSegmentada (tiene que tener una lista de Bienes, no un solo Bien)
    List<Bien> bienesDonados = donacion.getBienes();

    for (Bien bien : bienesDonados) {
      String nombreDelBien = bien.getDescripcion();

      if (esTextoInvalido(nombreDelBien)) {
        continue;
      }

      // Normalizo los textos para evitar falsos negativos por mayúsculas o espacios
      String nombreBienNormalizado = nombreDelBien.toLowerCase().trim();
      String necesidadNormalizada = descripcionNecesidad.toLowerCase().trim();

      // 1. Calculo la distancia Levenshtein
      int distanciaLevenshtein = calcularDistanciaLevenshtein(nombreBienNormalizado, necesidadNormalizada);

      // 2. Aplico la fórmula: 1 - (Dist / max(Longitud1, Longitud2))
      int longitudMaximaTexto = Math.max(nombreBienNormalizado.length(), necesidadNormalizada.length());
      double scoreTextualActual = SCORE_PERFECTO - ((double) distanciaLevenshtein / longitudMaximaTexto);

      // 3. Estrategia de búsqueda del mejor Match (Max)
      if (scoreTextualActual > maximoScoreEncontrado) {
        maximoScoreEncontrado = scoreTextualActual;
      }
    }

    return maximoScoreEncontrado;
  }


  public static int calcularDistanciaLevenshtein(String cadenaOrigen, String cadenaDestino) {
    char[] caracteresOrigen = cadenaOrigen.toCharArray();
    char[] caracteresDestino = cadenaDestino.toCharArray();

    int totalFilasOrigen = caracteresOrigen.length;
    int totalColumnasDestino = caracteresDestino.length;

    int[][] matrizDeDistancias = new int[totalFilasOrigen + 1][totalColumnasDestino + 1];

    for (int filaOrigen = 0; filaOrigen <= totalFilasOrigen; filaOrigen++) {
      matrizDeDistancias[filaOrigen][0] = filaOrigen;
    }

    for (int columnaDestino = 0; columnaDestino <= totalColumnasDestino; columnaDestino++) {
      matrizDeDistancias[0][columnaDestino] = columnaDestino;
    }

    for (int filaOrigen = 1; filaOrigen <= totalFilasOrigen; filaOrigen++) {
      for (int columnaDestino = 1; columnaDestino <= totalColumnasDestino; columnaDestino++) {

        int costoOperacionSustitucion = (caracteresOrigen[filaOrigen - 1] == caracteresDestino[columnaDestino - 1])
            ? COSTO_SIN_CAMBIOS
            : COSTO_SUSTITUCION;

        int distanciaEliminando = matrizDeDistancias[filaOrigen - 1][columnaDestino] + OPERACION_EDICION;
        int distanciaInsertando = matrizDeDistancias[filaOrigen][columnaDestino - 1] + OPERACION_EDICION;
        int distanciaSustituyendo = matrizDeDistancias[filaOrigen - 1][columnaDestino - 1] + costoOperacionSustitucion;

        matrizDeDistancias[filaOrigen][columnaDestino] = buscarMinimo(
            distanciaEliminando,
            distanciaInsertando,
            distanciaSustituyendo
        );
      }
    }

    return matrizDeDistancias[totalFilasOrigen][totalColumnasDestino];
  }

  private static int buscarMinimo(int costoEliminar, int costoInsertar, int costoSustituir) {
    return Math.min(costoEliminar, Math.min(costoInsertar, costoSustituir));
  }

  private static boolean esTextoInvalido(String texto) {
    return texto == null || texto.isBlank();
  }
}
