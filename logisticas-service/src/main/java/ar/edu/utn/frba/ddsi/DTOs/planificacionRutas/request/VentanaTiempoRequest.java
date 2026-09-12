package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VentanaTiempoRequest(
    @JsonProperty("start") String inicio,
    @JsonProperty("end") String fin
) {}
