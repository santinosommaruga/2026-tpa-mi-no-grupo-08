package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;

public interface RutaService {
    List<Ruta> traerRutas();
    Ruta traerRuta(String id);
    void eliminarRuta(String id);
    void iniciarRuta(String id);
    void planificar(PlanificacionRutaResponse response);
    void planificarPendientes();
    // Igual que planificarPendientes, pero devuelve cuántas entregas se mandaron a planificar
    int planificarPendientesAhora();
    void planificarPorLotes(List<String> idsEntregas);
}
