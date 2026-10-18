package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionDonacionesSegmentadasDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionSegmentadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import org.springframework.stereotype.Service;

import java.util.List;

// Donaciones, entidades y necesidades para las vistas del donante, admin y entidad
@Service
public class DonacionesService {
  private final DonacionesClient donacionesClient;

  public DonacionesService(DonacionesClient donacionesClient) {
    this.donacionesClient = donacionesClient;
  }

  public DonanteDTO donante(Long idDonante) {
    return donacionesClient.donante(idDonante);
  }

  public List<DonacionDTO> donacionesDelDonante(Long idDonante) {
    return donacionesClient.donacionesDelDonante(idDonante).donaciones();
  }

  public List<EntidadBeneficiariaDTO> entidades() {
    return donacionesClient.entidades();
  }

  public List<DonacionSegmentadaDTO> donacionesEnDeposito() {
    return donacionesClient.donacionesSegmentadas().donacionesSegmentadas();
  }

  public List<DonacionSegmentadaDTO> donacionesPendientesAsignacion() {
    return donacionesEnDeposito().stream()
        .filter(d -> "PENDIENTE".equals(d.estado()))
        .toList();
  }

  public void generarAsignacion() {
    donacionesClient.generarPropuestasAsignacion();
  }

  public List<NecesidadDTO> necesidades() {
    return donacionesClient.necesidades();
  }

  public void crearNecesidad(Object request) {
    donacionesClient.crearNecesidad(request);
  }

  public EntidadBeneficiariaDTO entidad(Long idEntidad) {
    return donacionesClient.entidad(idEntidad);
  }
}
