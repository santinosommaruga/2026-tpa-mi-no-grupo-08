package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CamionRequest(
    @JsonProperty("truckId") String idCamion,
    @JsonProperty("weightCapacityKg") Double capacidadPesoKG,
    @JsonProperty("volumeCapacityM3") Double capacidadVolumenM3
) {}
