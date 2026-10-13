package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.Clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.Clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImpl implements EntregaService {

    private final EntregaRepository entregaRepository;
    private final NotificacionLogisticaService notificacionService;
    private final IncentivosClient incentivosClient;
    private final DonacionesClient donacionesClient;

    @Autowired
    public EntregaServiceImpl(EntregaRepository entregaRepository,
                              NotificacionLogisticaService notificacionService,
                              IncentivosClient incentivosClient,
                              DonacionesClient donacionesClient) {
        this.entregaRepository = entregaRepository;
        this.notificacionService = notificacionService;
        this.incentivosClient = incentivosClient;
        this.donacionesClient = donacionesClient;
    }

    @Override
    public List<Entrega> obtenerEntregas() {
        return entregaRepository.obtenerEntregas();
    }

    @Override
    public Entrega obtenerEntrega(String id) {
        return entregaRepository.obtenerEntrega(id);
    }

    @Override
    public void modificarEntrega(String id, EntregaDTO entregaDTO) {
        // TODO: lógica para cuando se modifica el estado
    }

    @Override
    public void marcarNoRecibida(String id) {
        Entrega e = entregaRepository.findById(id);
        e.marcarNoRecibida();
        entregaRepository.save(e);
        notificacionService.notificarEntregaFallida(e, "No recibida");
    }

    @Override
    public void marcarEntregada(String id, String fotos) {
        Entrega e = entregaRepository.findById(id);
        e.marcarEntregada(fotos);
        entregaRepository.save(e);
        notificacionService.notificarEntregaExitosa(e);
        if (e.getDonacion() != null) {
            incentivosClient.donacionEntregada(e.getDonacion().getId());
        }
    }

    @Override
    public void iniciarTraslado(String id, EntregaDTO entregaDTO) {
        Entrega entrega = entregaRepository.findById(id);
        entregaRepository.iniciarTraslado(id, entregaDTO);
        notificacionService.notificarInicioRuta(entrega);
    }

    @Override
    public void completarEntrega(String id, EntregaDTO entregaDTO) {
        entregaRepository.completarEntrega(id, entregaDTO);
    }

    @Override
    public void noRecibida(String id, EntregaDTO entregaDTO) {
        entregaRepository.noRecibida(id, entregaDTO);
    }

    @Override
    public void vueltaDeposito(String id, EntregaDTO entregaDTO) {
        entregaRepository.vueltaDeposito(id, entregaDTO);
    }
}