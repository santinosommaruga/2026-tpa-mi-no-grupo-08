package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.Services.UbicacionService;
import ar.edu.utn.frba.ddsi.dto.UbicacionCamionMessage;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Posicion;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UbicacionServiceImpl implements UbicacionService {

    private static final String UBICACIONES_TOPIC = "/topic/ubicaciones";
    private final SimpMessagingTemplate messagingTemplate;
    private final EntregaService entregaService;

    public UbicacionServiceImpl(SimpMessagingTemplate messagingTemplate, EntregaService entregaService) {
        this.messagingTemplate = messagingTemplate;
        this.entregaService = entregaService;
    }



    @Override
    public void ProcesarNuevaUbicacion(UbicacionCamionMessage message) {

        messagingTemplate.convertAndSend(UBICACIONES_TOPIC, message);

        List<Entrega> entregas = entregaService.obtenerEntregas();
        Entrega entregaBuscada = entregas
                .stream()
                // TODO: Revisar .filter(entrega -> entrega.getEstadoEntrega().equals(EstadoEntrega.EN_TRANSLADO))
                .filter(entrega -> entrega.getCamion().getId().equals(message.camionId()))
                .findAny()
                .orElse(null);

        /*
        // TODO: Revisar, al parecer entregaService no conoce toDTO
        if (entregaBuscada != null) {
            Posicion posicionActual = new Posicion(message.latitud(),message.longitud());
            entregaBuscada.getRuta().setPosicionActual(posicionActual);
            EntregaDTO entregaDTO = entregaService.toDTO(entregaBuscada);
            entregaService.actualizarEntrega(entregaBuscada.getId(),  entregaDTO);
        }else{
            throw new ResourceNotFoundException("No se encontro la entrega en UbicacionesService");
        }*/



    }
}
