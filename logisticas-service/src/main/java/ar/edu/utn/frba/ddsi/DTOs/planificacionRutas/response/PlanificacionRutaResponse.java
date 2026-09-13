package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PlanificacionRutaResponse(
        @JsonProperty("request_id") String planificacionID,
        @JsonProperty("event_id") String eventoID,
        @JsonProperty("event_type") String tipoEvento,
        @JsonProperty("timestamp") String timestamp,
        @JsonProperty("data") PlanificacionDataResponse data
) {}
