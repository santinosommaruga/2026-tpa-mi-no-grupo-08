package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

public interface NotificacionAsignacionService {
  void notificarEntidad(Donacion donacion, EntidadBeneficiaria entidad);
  void notificarDonante(Donacion donacion, EntidadBeneficiaria entidad);
}