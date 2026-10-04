package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;

public interface EntregaService {

    List<Entrega> obtenerEntregas();

    Entrega obtenerEntrega(String id);

    void modificarEntrega(String id, EntregaDTO entregaDTO);

    void marcarNoRecibida(String id);

    void marcarEntregada(String id, String fotos);

    void iniciarTraslado(String id, EntregaDTO entregaDTO);

    void completarEntrega(String id, EntregaDTO entregaDTO);

    void noRecibida(String id, EntregaDTO entregaDTO);

    void vueltaDeposito(String id, EntregaDTO entregaDTO);
}
