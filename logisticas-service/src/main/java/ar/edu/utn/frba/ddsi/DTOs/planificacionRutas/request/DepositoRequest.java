package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DepositoRequest(
    @JsonProperty("latitude") Double latitud,
    @JsonProperty("longitude") Double longitud,
    @JsonProperty("address") String direccion
) {}
