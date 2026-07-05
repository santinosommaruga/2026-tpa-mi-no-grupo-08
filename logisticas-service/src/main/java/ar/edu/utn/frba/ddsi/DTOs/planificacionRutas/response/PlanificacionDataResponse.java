package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record PlanificacionDataResponse(
        @JsonProperty("routes") List<RutaCalculadaResponse> rutas,
        @JsonProperty("unassignedDeliveries") List<String> entregasNoAsignadas
) {}
