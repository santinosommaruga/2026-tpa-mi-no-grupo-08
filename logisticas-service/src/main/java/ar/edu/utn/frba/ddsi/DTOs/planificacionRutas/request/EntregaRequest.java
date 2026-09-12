package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EntregaRequest(
    @JsonProperty("deliveryCode") String codigoEntrega,
    @JsonProperty("latitude") Double latitud,
    @JsonProperty("longitude") Double longitud,
    @JsonProperty("address") String direccion,
    @JsonProperty("WeightKg") Double pesoKG,
    @JsonProperty("VolumeM3") Double volumenM3
) {}
