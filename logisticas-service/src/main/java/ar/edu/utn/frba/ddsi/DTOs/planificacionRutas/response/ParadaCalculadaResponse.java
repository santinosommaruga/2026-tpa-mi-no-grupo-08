package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ParadaCalculadaResponse(
        @JsonProperty("stopNumber") Integer numeroParada,
        @JsonProperty("deliveryCode") String codigoEntrega,
        @JsonProperty("estimatedArrivalTime") String horaLlegadaEstimada
) {}
