package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;

public interface RutaService {
    List<Ruta> traerRutas();
    RutaDTO traerRuta(String id);
    void crearRuta(Ruta ruta);
    void modificarRuta(String id, RutaDTO ruta);
    void iniciarRuta(String id, RutaDTO rutaDTO);
    void planificar(PlanificacionRutaResponse response);
    void planificarPorLotes(List<String> idsEntregas);
}
