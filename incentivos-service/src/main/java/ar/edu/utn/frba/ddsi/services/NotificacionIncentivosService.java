package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;

public interface NotificacionIncentivosService {
  void notificarMisionCompletada(Long donanteId, Mision mision);
  void notificarCambioCategoria(Long donanteId, Categoria nuevaCategoria);
}