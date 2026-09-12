package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NotificacionAsignacionService;
import org.springframework.stereotype.Service;

//import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;

@Service
public class AsignacionServiceImpl /*implements AsignacionService*/ {

  private final NotificacionAsignacionService notificacionAsignacionService;

  public AsignacionServiceImpl(NotificacionAsignacionService notificacionAsignacionService) {
    this.notificacionAsignacionService = notificacionAsignacionService;
  }

  //@Override
  public void asignarDonacion(Donacion donacion, EntidadBeneficiaria entidad) {
    // TODO: lógica de asignación

    // Evento 2 - notificar a la entidad beneficiaria
    notificacionAsignacionService.notificarEntidad(donacion, entidad);

    // Evento 3 - notificar al donante
    notificacionAsignacionService.notificarDonante(donacion, entidad);
  }
}