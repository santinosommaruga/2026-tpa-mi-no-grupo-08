package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaCruce;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.variables.VariableCoberturaDeVolumen;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.variables.VariableSimilitudTextual;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.variables.VariableTipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class AlgoritmoCompatibilidadSemantica implements AlgoritmoMatchmaking {
  private static final int MAXIMO_RANKING = 10;
  private static final String NOMBRE_ALGORITMO = "COMPATIBILIDAD_SEMANTICA";

  static private double PESO_TEXTUAL = 0.40;
  static private double PESO_VOLUMEN = 0.40;
  static private double PESO_TIPO = 0.20;

  @Override
  public List<PropuestaCruce> generarRanking(List<Necesidad> necesidades, DonacionSegmentada donacion) {

    List<PropuestaCruce> todasLasPropuestas = new ArrayList<>();

    for (Necesidad necesidad : necesidades) {

      // Misma subcategoría obligatoriamente
      if (!necesidad.getSubcategoria().equals(donacion.getSubcategoria())) {
        continue;
      }

      double x1 = VariableSimilitudTextual.calcular(donacion, necesidad);
      double x2 = VariableCoberturaDeVolumen.calcular(donacion, necesidad);
      double x3 = VariableTipoNecesidad.calcular(necesidad);

      // ECUACIÓN DEL ENUNCIADO: Ssem = a1 * x1^2 + a2 * x2 + a3 * x3
      double scoreSemantico = (PESO_TEXTUAL * Math.pow(x1, 2))
          + (PESO_VOLUMEN * x2)
          + (PESO_TIPO * x3);

      PropuestaCruce propuesta = new PropuestaCruce(
          donacion,
          necesidad,
          scoreSemantico,
          NOMBRE_ALGORITMO
      );
      todasLasPropuestas.add(propuesta);
    }

    // Ordeno los resultados de mayor score a menor filtro el top 10
    return todasLasPropuestas.stream()
        .sorted((p1, p2) -> Double.compare(p2.score(), p1.score()))
        .limit(MAXIMO_RANKING)
        .toList();
  }
}
