package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.services.NotificacionAsignacionService;
import org.springframework.stereotype.Service;

@Service
public class NotificacionAsignacionServiceImpl implements NotificacionAsignacionService {

  private final NotificacionPublisher notificacionPublisher ;

  public NotificacionAsignacionServiceImpl(NotificacionPublisher  notificacionPublisher ) {
    this.notificacionPublisher  = notificacionPublisher ;
  }

  @Override
  public void notificarEntidad(Donacion donacion, EntidadBeneficiaria entidad) {
    // TODO: completar cuando el dominio esté definido
  }

  @Override
  public void notificarDonante(Donacion donacion, EntidadBeneficiaria entidad) {
    // TODO: completar cuando el dominio esté definido
  }
}