package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

// Webhook del planificador: event_type routing.completed (con data) o routing.failed (con error)
@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanificacionRutaResponse(
        @JsonProperty("request_id") String planificacionID,
        @JsonProperty("event_id") String eventoID,
        @JsonProperty("event_type") String tipoEvento,
        @JsonProperty("timestamp") String timestamp,
        @JsonProperty("data") PlanificacionDataResponse data,
        @JsonProperty("error") Map<String, Object> error
) {
    public boolean fallo() {
        return error != null || "routing.failed".equals(tipoEvento);
    }
}
