package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.Clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImpl implements EntregaService {

    private final EntregaRepository entregaRepository;
    private final NotificacionLogisticaService notificacionLogisticaService;
    private final IncentivosClient incentivosClient;

    public EntregaServiceImpl(EntregaRepository entregaRepository,
                              NotificacionLogisticaService notificacionLogisticaService,
                              IncentivosClient incentivosClient) {
        this.entregaRepository = entregaRepository;
        this.notificacionLogisticaService = notificacionLogisticaService;
        this.incentivosClient = incentivosClient;
    }

    @Override
    public List<Entrega> obtenerEntregas() {
        return entregaRepository.obtenerEntregas();
    }

    @Override
    public Entrega obtenerEntrega(Long id) {
        return entregaRepository.obtenerEntrega(id);
    }

    @Override
    public void modificarEntrega(long id, EntregaDTO entregaDTO) {
        // TODO: lógica para cuando se modifica el estado
    }

    @Override
    public void marcarNoRecibida(Long id) {
        Entrega e = entregaRepository.findById(id);
        e.marcarNoRecibida();
        entregaRepository.save(e);
        notificacionLogisticaService.notificarEntregaFallida(e, "No recibida");
    }

    @Override
    public void marcarEntregada(Long id, String fotos) {
        Entrega e = entregaRepository.findById(id);
        e.marcarEntregada(fotos);
        entregaRepository.save(e);
        notificacionLogisticaService.notificarEntregaExitosa(e);
        incentivosClient.donacionEntregada(e.getDonacion().getId());
    }

    @Override
    public void iniciarTraslado(long id, EntregaDTO entregaDTO) {
        Entrega entrega = entregaRepository.findById(id);
        entregaRepository.iniciarTraslado(id, entregaDTO);
        notificacionLogisticaService.notificarInicioRuta(entrega);
        //Lo complete para que me funcione la notificacion, puede que no sea asi.
    }

    @Override
    public void completarEntrega(long id, EntregaDTO entregaDTO) {
        entregaRepository.completarEntrega(id, entregaDTO);
    }

    @Override
    public void noRecibida(long id, EntregaDTO entregaDTO) {
        entregaRepository.noRecibida(id, entregaDTO);
    }

    @Override
    public void vueltaDeposito(long id, EntregaDTO entregaDTO) {
        entregaRepository.vueltaDeposito(id, entregaDTO);
    }
}