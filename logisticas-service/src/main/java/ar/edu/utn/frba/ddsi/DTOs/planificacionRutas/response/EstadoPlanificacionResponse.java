package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

// Respuesta de GET /api/v1/plan-route/{id} (polling): status PENDING, PROCESSING, COMPLETED o FAILED
@JsonIgnoreProperties(ignoreUnknown = true)
public record EstadoPlanificacionResponse(
        @JsonProperty("requestId") String planificacionID,
        @JsonProperty("status") String estado,
        @JsonProperty("result") PlanificacionDataResponse resultado,
        @JsonProperty("error") Map<String, Object> error
) {}
