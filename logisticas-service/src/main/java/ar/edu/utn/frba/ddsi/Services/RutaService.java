package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;

public interface RutaService {
    List<Ruta> traerRutas();
    RutaDTO traerRuta(long id);
    void crearRuta(Ruta ruta);
    void modificarRuta(long id, RutaDTO ruta);
    void iniciarRuta(long id, RutaDTO rutaDTO);
    void planificar(PlanificacionRutaResponse response);
    void planificarPorLotes(List<Long> idsEntregas);
}
