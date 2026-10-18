package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

import java.util.List;
import java.util.Map;

public record PropuestasDashboardResponse(
    List<PropuestaAsignacionResponse> coincidencias,
    Map<String, List<PropuestaAsignacionResponse>> porAlgoritmo
) {}
