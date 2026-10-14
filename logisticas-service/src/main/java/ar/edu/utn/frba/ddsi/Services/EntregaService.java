package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;

public interface EntregaService {

    List<Entrega> obtenerEntregas();

    Entrega obtenerEntrega(String id);

    void confirmarEntrega(String id, List<String> fotos);

    void agregarFotos(String id, List<String> fotos);

    void marcarNoRecibida(String id, String motivo);

    void vueltaDeposito(String id);
}
