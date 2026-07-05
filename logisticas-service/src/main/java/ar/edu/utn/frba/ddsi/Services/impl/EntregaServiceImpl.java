package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.Clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.Services.NotificacionService;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImpl implements EntregaService {

    private EntregaRepository entregaRepository;
    private NotificacionLogisticaService notificacionService;
    private IncentivosClient incentivosClient;
    @Autowired
    public EntregaServiceImpl(EntregaRepository entregaRepository,
                              NotificacionLogisticaService notificacionService,
                              IncentivosClient incentivosClient) {
        this.entregaRepository = entregaRepository;
        this.notificacionService = notificacionService;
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
        notificacionService.notificarEntregaFallida(e, "No recibida");
    }

    @Override
    public void marcarEntregada(Long id, String fotos) {
        Entrega e = entregaRepository.findById(id);
        e.marcarEntregada(fotos);
        entregaRepository.save(e);
        notificacionService.notificarEntregaExitosa(e);
        incentivosClient.donacionEntregada(e.getDonacion().getId());
    }

    @Override
    public void iniciarTraslado(long id, EntregaDTO entregaDTO) {
        Entrega entrega = entregaRepository.findById(id);
        entregaRepository.iniciarTraslado(id, entregaDTO);
        notificacionService.notificarInicioRuta(entrega);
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