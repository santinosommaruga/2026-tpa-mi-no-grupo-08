package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;

public interface EntregaService {

    List<Entrega> obtenerEntregas();

    Entrega obtenerEntrega(Long id);

    void modificarEntrega(long id, EntregaDTO entregaDTO);

    void marcarNoRecibida(Long id);

    void marcarEntregada(Long id, String fotos);

    void iniciarTraslado(long id, EntregaDTO entregaDTO);

    void completarEntrega(long id, EntregaDTO entregaDTO);

    void noRecibida(long id, EntregaDTO entregaDTO);

    void vueltaDeposito(long id, EntregaDTO entregaDTO);
}
