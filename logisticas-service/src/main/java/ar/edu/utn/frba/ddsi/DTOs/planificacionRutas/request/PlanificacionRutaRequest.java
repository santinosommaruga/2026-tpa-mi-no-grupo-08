package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record PlanificacionRutaRequest(
    @JsonProperty("requestId") String planificacionId,
    @JsonProperty("timeWindow") VentanaTiempoRequest ventanaTiempo,
    @JsonProperty("warehouse") DepositoRequest deposito,
    @JsonProperty("deliveries") List<EntregaRequest> dataEntregas,
    @JsonProperty("trucks") List<CamionRequest> camiones
) {}
