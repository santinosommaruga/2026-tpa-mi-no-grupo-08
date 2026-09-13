package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaCruce;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoEstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class AlgoritmoPrioridadSubAtendidos implements AlgoritmoMatchmaking {
  static float FACTOR_SUAVISADOR = 0.1f;
  private static final String NOMBRE_ALGORITMO = "PRIORIDAD-SUBATENDIDOS";
  private static final int MAXIMO_RANKING = 10;


  // Las donaciones segmentadas nos tienen que llegar las que tengan estado "ENTREGADO" o "EN_DEPOSITO"
  @Override
  public List<PropuestaCruce> generarRanking(List<Necesidad> necesidades, DonacionSegmentada donacionSegmentada) {

    List<PropuestaCruce> todasLasPropuestas = new ArrayList<>();

    List<Necesidad> necesidadesFiltradas = necesidades.stream()
            // Solo solicitudes pendientes
            .filter(necesidad ->
                    necesidad.getSolicitud().getTipoEstadoSolicitud() == TipoEstadoSolicitud.PENDIENTE
            )

            // Que tengan al menos un item matcheable
            .filter(necesidad ->
                    matcheaCon(necesidad, donacionSegmentada)
            )
            .toList();

    for (Necesidad necesidad : necesidadesFiltradas) {

      double score = prioridad(cantidadDonacionesUltimoTrimestre(necesidades, necesidad));

      PropuestaCruce propuestaCruce = new PropuestaCruce(
              donacionSegmentada,
              necesidad,
              score,
              NOMBRE_ALGORITMO
      );
      todasLasPropuestas.add(propuestaCruce);
    }

    return todasLasPropuestas.stream()
            .sorted((p1, p2) -> Double.compare(p2.score(), p1.score()))
            .limit(MAXIMO_RANKING)
            .toList();
  }


  private float prioridad(Long cantidadDonacionesRecibidas){
    float dividendo = 1 + FACTOR_SUAVISADOR * cantidadDonacionesRecibidas;
    return 1 / dividendo;
  }

  private Long cantidadDonacionesUltimoTrimestre(List<Necesidad> necesidades, Necesidad necesidadActual){
    EntidadBeneficiaria entidadSolicitanteActual = necesidadActual.getSolicitud().getEntidadSolicitante();
    LocalDate haceTresMeses = LocalDate.now().minusMonths(3);

    long cantidad = 0;

    for (Necesidad necesidad : necesidades) {

      boolean mismaEntidad =
              necesidad.getSolicitud().getEntidadSolicitante().equals(entidadSolicitanteActual);

      boolean entregada =
              necesidad.getSolicitud().getTipoEstadoSolicitud().equals(TipoEstadoSolicitud.ENTREGADA);

      boolean dentroDelTrimestre =
              !necesidad.getSolicitud().getFechaRegistro().isBefore(haceTresMeses);

      if (mismaEntidad && entregada && dentroDelTrimestre) {
        cantidad++;
      }
    }

    return cantidad;
  }

  private boolean matcheaCon(Necesidad necesidad, DonacionSegmentada donacion){
    boolean mismaSubcategoria = necesidad.getSubcategoria().equals(donacion.getSubcategoria());
    boolean necesitaAlgo = necesidad.getTipoEstadoNecesidad() == TipoEstadoNecesidad.NO_CUBIERTA || necesidad.getTipoEstadoNecesidad() == TipoEstadoNecesidad.PARCIALMENTE_CUBIERTA;
    return mismaSubcategoria && necesitaAlgo;
  }
}
