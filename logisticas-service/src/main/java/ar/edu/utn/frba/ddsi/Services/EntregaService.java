package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.CrearEntregaRequest;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;

public interface EntregaService {

    List<Entrega> obtenerEntregas();

    Entrega obtenerEntrega(String id);

    Entrega crearEntrega(CrearEntregaRequest request);

    Entrega modificarEntrega(String id, CrearEntregaRequest request);

    void eliminarEntrega(String id);

    void confirmarEntrega(String id, List<String> fotos);

    void agregarFotos(String id, List<String> fotos);

    void marcarNoRecibida(String id, String motivo);

    void vueltaDeposito(String id);
}
