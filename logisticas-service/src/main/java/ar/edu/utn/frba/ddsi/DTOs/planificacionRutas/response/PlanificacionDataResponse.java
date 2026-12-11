package ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanificacionDataResponse(
        @JsonProperty("routes") List<RutaCalculadaResponse> rutas,
        // El planificador las manda como objetos {deliveryCode, reason}; se aceptan también códigos sueltos
        @JsonProperty("unassignedDeliveries") List<Object> entregasNoAsignadas
) {
    public List<String> codigosNoAsignados() {
        if (entregasNoAsignadas == null) return List.of();
        return entregasNoAsignadas.stream()
                .map(e -> e instanceof Map<?, ?> m ? m.get("deliveryCode") : e)
                .filter(Objects::nonNull)
                .map(Object::toString)
                .toList();
    }
}
