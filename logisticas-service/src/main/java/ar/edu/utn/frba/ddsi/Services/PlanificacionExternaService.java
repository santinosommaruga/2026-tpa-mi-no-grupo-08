package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.EstadoPlanificacionResponse;

import java.util.List;

public interface PlanificacionExternaService {
    void planificarEntregas(List<String> idsEntregas);

    // GET /plan-route/{id}: estado y resultado de un pedido (polling)
    EstadoPlanificacionResponse consultarEstado(String idPlanificacion);
}
