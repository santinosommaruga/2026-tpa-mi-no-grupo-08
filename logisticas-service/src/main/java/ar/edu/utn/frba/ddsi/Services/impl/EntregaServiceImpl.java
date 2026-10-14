package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.Clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.Services.TrazabilidadDonacionService;
import ar.edu.utn.frba.ddsi.models.entities.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImpl implements EntregaService {

    private final EntregaRepository entregaRepository;
    private final RutaRepository rutaRepository;
    private final NotificacionLogisticaService notificacionService;
    private final IncentivosClient incentivosClient;
    private final TrazabilidadDonacionService trazabilidad;

    public EntregaServiceImpl(EntregaRepository entregaRepository,
                              RutaRepository rutaRepository,
                              NotificacionLogisticaService notificacionService,
                              IncentivosClient incentivosClient,
                              TrazabilidadDonacionService trazabilidad) {
        this.entregaRepository = entregaRepository;
        this.rutaRepository = rutaRepository;
        this.notificacionService = notificacionService;
        this.incentivosClient = incentivosClient;
        this.trazabilidad = trazabilidad;
    }

    @Override
    public List<Entrega> obtenerEntregas() {
        return entregaRepository.findAll();
    }

    @Override
    public Entrega obtenerEntrega(String id) {
        return entregaRepository.findById(id);
    }

    @Override
    public void confirmarEntrega(String id, List<String> fotos) {
        Entrega entrega = entregaRepository.findById(id);
        entrega.marcarEntregada(fotos);
        entregaRepository.save(entrega);
        trazabilidad.entregada(entrega);
        notificacionService.notificarEntregaExitosa(entrega);
        Donante donante = entrega.getDonacion() == null ? null : entrega.getDonacion().getDonante();
        if (donante != null && donante.getId() != null) {
            incentivosClient.donacionEntregada(donante.getId());
        }
        finalizarRutaSiTermino(entrega.getRutaId());
    }

    @Override
    public void agregarFotos(String id, List<String> fotos) {
        if (fotos == null || fotos.isEmpty()) {
            throw new IllegalArgumentException("Hay que enviar al menos una foto");
        }
        Entrega entrega = entregaRepository.findById(id);
        entrega.agregarFotos(fotos);
        entregaRepository.save(entrega);
    }

    @Override
    public void marcarNoRecibida(String id, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Hay que indicar por qué no se realizó la entrega");
        }
        Entrega entrega = entregaRepository.findById(id);
        entrega.marcarNoRecibida(motivo);
        entregaRepository.save(entrega);
        trazabilidad.entregaFallida(entrega, motivo);
        notificacionService.notificarEntregaFallida(entrega, motivo);
        finalizarRutaSiTermino(entrega.getRutaId());
    }

    @Override
    public void vueltaDeposito(String id) {
        Entrega entrega = entregaRepository.findById(id);
        entrega.regresarADeposito();
        entregaRepository.save(entrega);
        trazabilidad.enDeposito(entrega);
    }

    private void finalizarRutaSiTermino(String rutaId) {
        if (rutaId == null) {
            return;
        }
        boolean quedanEnTraslado = entregaRepository.findByRutaId(rutaId).stream()
                .anyMatch(e -> e.getEstadoEntrega() == EstadoEntrega.EN_TRASLADO);
        if (!quedanEnTraslado) {
            Ruta ruta = rutaRepository.findById(rutaId);
            ruta.finalizar();
            rutaRepository.save(ruta);
        }
    }
}
