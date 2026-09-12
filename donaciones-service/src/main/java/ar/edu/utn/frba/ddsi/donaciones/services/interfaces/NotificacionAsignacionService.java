package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

public interface NotificacionAsignacionService {
  void notificarEntidad(Donacion donacion, EntidadBeneficiaria entidad);
  void notificarDonante(Donacion donacion, EntidadBeneficiaria entidad);
}