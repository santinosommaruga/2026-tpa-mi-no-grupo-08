package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

public interface NotificacionAsignacionService {
  /** Verifica que la entidad y el donante tengan al menos un contacto; si no, lanza BusinessException. */
  void validarContactos(DonacionSegmentada donacion, EntidadBeneficiaria entidad);
  void notificarEntidad(DonacionSegmentada donacion, EntidadBeneficiaria entidad);
  void notificarDonante(DonacionSegmentada donacion, EntidadBeneficiaria entidad);
}