package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RutaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaPublicaDTO;

import java.util.List;
import java.util.Map;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.HojaDeRutaDTO;

// Le pega al servicio de logística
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

    // Entregas concretadas que se pueden mostrar sin iniciar sesión (mapa público)
    public List<EntregaPublicaDTO> entregasPublicas() {
        return llamar(() -> http.get().uri(BASE + "/entregas/publicas").retrieve()
            .body(new ParameterizedTypeReference<List<EntregaPublicaDTO>>() {}));
    }

    public EntregaDTO obtenerEntrega(String id) {
        return llamar(() -> http.get().uri(BASE + "/entregas/{id}", id).retrieve().body(EntregaDTO.class));
    }

    // Confirma la entrega con las URLs de las fotos
    public void confirmarEntrega(String id, List<String> fotos) {
        ejecutar(() -> http.post().uri(BASE + "/entregas/{id}/entrega-completada", id)
                .body(Map.of("fotos", fotos)).retrieve().toBodilessEntity());
    }

    // La entrega no llegó, con el motivo
    public void marcarNoRecibida(String id, String motivo) {
        ejecutar(() -> http.post().uri(BASE + "/entregas/{id}/no-recibida", id)
                .body(Map.of("motivo", motivo)).retrieve().toBodilessEntity());
    }

    // Planifica ya las entregas pendientes, sin esperar al proceso de la noche
    // Devuelve cuántas entregas se mandaron al planificador (0 si no había pendientes sin ruta)
    public int planificarPendientes() {
        java.util.Map<?, ?> r = llamar(() -> http.post().uri(BASE + "/rutas/planificar").retrieve().body(java.util.Map.class));
        return r != null && r.get("entregas") instanceof Number n ? n.intValue() : 0;
    }

    // Pedidos al planificador que todavía no tienen resultado
    public int planificacionesEnCurso() {
        java.util.Map<?, ?> r = llamar(() -> http.get().uri(BASE + "/rutas/planificaciones/en-curso").retrieve().body(java.util.Map.class));
        return r != null && r.get("cantidad") instanceof Number n ? n.intValue() : 0;
    }


    public HojaDeRutaDTO hojaDeRuta(Long idChofer) {
        return llamar(() -> http.get().uri(BASE + "/choferes/{idChofer}/ruta", idChofer).retrieve().body(HojaDeRutaDTO.class));
    }

    public void iniciarRuta(String idRuta) {
        ejecutar(() -> http.post().uri(BASE + "/rutas/{id}/inicio", idRuta).retrieve().toBodilessEntity());
    }

    // El chofer informa desde el destino que no pudo entregar (logística valida que la entrega sea de su ruta)
    public void registrarEntregaFallida(Long idChofer, String idEntrega, String motivo) {
        ejecutar(() -> http.post().uri(BASE + "/choferes/{idChofer}/entregas/{idEntrega}/fallida", idChofer, idEntrega)
                .body(Map.of("motivo", motivo)).retrieve().toBodilessEntity());
    }

    // La donación de una entrega fallida volvió físicamente al depósito: queda PENDIENTE para replanificar
    public void vueltaDeposito(String idEntrega) {
        ejecutar(() -> http.post().uri(BASE + "/entregas/{id}/vuelta-deposito", idEntrega).retrieve().toBodilessEntity());
    }
}
