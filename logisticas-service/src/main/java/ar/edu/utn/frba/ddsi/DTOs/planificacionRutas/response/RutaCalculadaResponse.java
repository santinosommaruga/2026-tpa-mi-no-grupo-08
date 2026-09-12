package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record RutaCalculadaResponse(
        @JsonProperty("truckId") String idCamion,
        @JsonProperty("assignedRouteId") String idRutaAsignada,
        @JsonProperty("totalDistanceKm") Double distanciaTotalKm,
        @JsonProperty("totalDurationMins") Integer duracionTotalMins,
        @JsonProperty("estimatedStartTime") String horaInicioEstimada,
        @JsonProperty("estimatedEndTime") String horaFinEstimada,
        @JsonProperty("stops") List<ParadaCalculadaResponse> paradas
) {}
