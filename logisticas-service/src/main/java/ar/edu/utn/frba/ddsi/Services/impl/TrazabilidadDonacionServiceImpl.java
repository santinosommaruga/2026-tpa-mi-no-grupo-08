package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.Clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.DTOs.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.Services.TrazabilidadDonacionService;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.observabilidad.MetricasLogistica;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TrazabilidadDonacionServiceImpl implements TrazabilidadDonacionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TrazabilidadDonacionServiceImpl.class);

    private final DonacionesClient donacionesClient;
    private final MetricasLogistica metricas;

    public TrazabilidadDonacionServiceImpl(DonacionesClient donacionesClient, MetricasLogistica metricas) {
        this.donacionesClient = donacionesClient;
        this.metricas = metricas;
    }

    @Override
    public void listaParaEntregar(Entrega entrega) {
        cambiar(entrega, "LISTA", "Se planificó una ruta que incluye la donación");
    }

    @Override
    public void enCamino(Entrega entrega) {
        String camion = entrega.getPatenteCamion() == null ? "" : " (camión " + entrega.getPatenteCamion() + ")";
        cambiar(entrega, "EN_CAMINO", "El camión inició el recorrido" + camion);
    }

    @Override
    public void entregada(Entrega entrega) {
        cambiar(entrega, "ENTREGADA", "La entidad beneficiaria confirmó la recepción");
    }

    @Override
    public void entregaFallida(Entrega entrega, String motivo) {
        cambiar(entrega, "ENTREGA_FALLIDA", motivo);
    }

    @Override
    public void enDeposito(Entrega entrega) {
        cambiar(entrega, "EN_DEPOSITO", "La donación volvió al depósito");
    }

    private void cambiar(Entrega entrega, String estado, String descripcion) {
        if (entrega.getDonacion() == null || entrega.getDonacion().getId() == null) {
            LOGGER.warn("La entrega {} no tiene donación asociada; no se informa el estado {}", entrega.getId(), estado);
            metricas.cambioDeEstado(estado, "sin_donacion");
            return;
        }
        Long idDonacion = entrega.getDonacion().getId();
        try {
            donacionesClient.cambiarEstado(idDonacion, new CambioEstadoDonacionRequest(idDonacion, estado, descripcion));
            metricas.cambioDeEstado(estado, "informado");
        } catch (FeignException e) {
            LOGGER.warn("No se pudo informar el estado {} de la donación {}: {}", estado, idDonacion, e.getMessage());
            metricas.cambioDeEstado(estado, "error");
        }
    }
}
