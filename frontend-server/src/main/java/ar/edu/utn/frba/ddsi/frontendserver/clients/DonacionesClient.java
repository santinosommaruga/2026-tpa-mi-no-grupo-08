package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionDonacionesSegmentadasDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionEntidadesDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionesDelDonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

// Le pega al servicio de donaciones
@Component
public class DonacionesClient extends ApiClient {
  private static final String BASE = "";

  public DonacionesClient(@Value("${donaciones.service.url:http://localhost:8080}") String baseUrl) {
    super(baseUrl, "Donaciones");
  }

  // Donante

  public DonanteDTO donante(Long idDonante) {
    return llamar(() -> http.get().uri(BASE + "/donantes/{id}", idDonante)
        .retrieve().body(DonanteDTO.class));
  }

  public DonacionesDelDonanteDTO donacionesDelDonante(Long idDonante) {
    return llamar(() -> http.get().uri(BASE + "/donantes/{id}/donaciones", idDonante)
        .retrieve().body(DonacionesDelDonanteDTO.class));
  }

  // Entidades beneficiarias

  public List<EntidadBeneficiariaDTO> entidades() {
    return llamar(() -> http.get().uri(BASE + "/entidades-beneficiarias")
        .retrieve().body(ColeccionEntidadesDTO.class)).entidadesBeneficiarias();
  }

  public EntidadBeneficiariaDTO entidad(Long idEntidad) {
    return llamar(() -> http.get().uri(BASE + "/entidades-beneficiarias/{id}", idEntidad)
        .retrieve().body(EntidadBeneficiariaDTO.class));
  }

  // Donaciones segmentadas (depósito)

  public List<NecesidadDTO> necesidades() {
    return llamar(() -> http.get().uri(BASE + "/necesidades")
        .retrieve().body(new ParameterizedTypeReference<List<NecesidadDTO>>() {}));
  }

  public NecesidadDTO crearNecesidad(Object request) {
    return llamar(() -> http.post().uri(BASE + "/necesidades")
        .body(request).retrieve().body(NecesidadDTO.class));
  }

  public ColeccionDonacionesSegmentadasDTO donacionesSegmentadas() {
    return llamar(() -> http.get().uri(BASE + "/donaciones/segmentadas")
        .retrieve().body(ColeccionDonacionesSegmentadasDTO.class));
  }

  // Matchmaking

  public void generarPropuestasAsignacion() {
    ejecutar(() -> http.post().uri(BASE + "/donaciones/propuestas-asignacion")
        .retrieve().toBodilessEntity());
  }

  public void confirmarAsignacion(Long idPropuesta) {
    ejecutar(() -> http.patch().uri(BASE + "/donaciones/propuestas-asignacion/{id}", idPropuesta)
        .retrieve().toBodilessEntity());
  }
}
