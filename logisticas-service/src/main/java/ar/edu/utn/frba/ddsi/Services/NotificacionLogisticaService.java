package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

public interface NotificacionLogisticaService {
  void notificarInicioRuta(Entrega entrega);
  void notificarEntregaExitosa(Entrega entrega);
  void notificarEntregaFallida(Entrega entrega, String motivo);
}