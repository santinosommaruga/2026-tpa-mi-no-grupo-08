package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

public interface NotificacionAsignacionService {
  void notificarEntidad(DonacionSegmentada donacion, EntidadBeneficiaria entidad);
  void notificarDonante(DonacionSegmentada donacion, EntidadBeneficiaria entidad);
}