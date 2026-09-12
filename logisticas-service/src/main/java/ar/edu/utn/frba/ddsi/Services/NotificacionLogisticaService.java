package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import java.util.List;

public interface NotificacionLogisticaService {
  void notificarInicioRuta(List<Entrega> entregas);
  void notificarEntregaExitosa(Entrega entrega);
  void notificarEntregaFallida(Entrega entrega, String motivo);
}