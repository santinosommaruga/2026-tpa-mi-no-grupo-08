package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RutaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

// Cliente HTTP de logisticas-service
@Component
public class LogisticaClient extends ApiClient {
    private static final String BASE = "/logisticas-service";

    public LogisticaClient(@Value("${logisticas.service.url:http://localhost:8083}") String baseUrl) {
        super(baseUrl, "Logística");
    }

    public List<CamionDTO> listarCamiones() {
        return llamar(() -> http.get().uri(BASE + "/camiones").retrieve()
                .body(new ParameterizedTypeReference<List<CamionDTO>>() {}));
    }

    public CamionDTO crearCamion(CamionDTO camion) {
        return llamar(() -> http.post().uri(BASE + "/camiones").body(camion).retrieve().body(CamionDTO.class));
    }

    public CamionDTO modificarCamion(String id, CamionDTO camion) {
        return llamar(() -> http.put().uri(BASE + "/camiones/{id}", id).body(camion).retrieve().body(CamionDTO.class));
    }

    public void eliminarCamion(String id) {
        ejecutar(() -> http.delete().uri(BASE + "/camiones/{id}", id).retrieve().toBodilessEntity());
    }

    public List<RutaDTO> listarRutas() {
        return llamar(() -> http.get().uri(BASE + "/rutas").retrieve()
                .body(new ParameterizedTypeReference<List<RutaDTO>>() {}));
    }

    public List<EntregaDTO> listarEntregas() {
        return llamar(() -> http.get().uri(BASE + "/entregas").retrieve()
                .body(new ParameterizedTypeReference<List<EntregaDTO>>() {}));
    }

    // Planifica ahora las entregas pendientes (lo mismo que hace el proceso nocturno)
    public void planificarPendientes() {
        ejecutar(() -> http.post().uri(BASE + "/rutas/planificar").retrieve().toBodilessEntity());
    }
}
