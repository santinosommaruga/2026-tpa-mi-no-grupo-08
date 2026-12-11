package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.UbicacionRutaDTO;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.UbicacionService;
import ar.edu.utn.frba.ddsi.dto.UbicacionCamionMessage;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Posicion;
import ar.edu.utn.frba.ddsi.observabilidad.MetricasLogistica;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class UbicacionServiceImpl implements UbicacionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UbicacionServiceImpl.class);

    private static final String TOPIC_DASHBOARD = "/topic/ubicaciones";
    private static final String TOPIC_RUTA = "/topic/rutas/";
    private final SimpMessagingTemplate messagingTemplate;
    private final RutaRepository rutaRepository;
    private final MetricasLogistica metricas;

    public UbicacionServiceImpl(SimpMessagingTemplate messagingTemplate, RutaRepository rutaRepository, MetricasLogistica metricas) {
        this.messagingTemplate = messagingTemplate;
        this.rutaRepository = rutaRepository;
        this.metricas = metricas;
    }

    @Override
    public void procesarNuevaUbicacion(UbicacionCamionMessage message) {
        if (!esValida(message)) {
            LOGGER.warn("Se descarta una ubicación inválida: {}", message);
            metricas.ubicacionRecibida("descartada");
            return;
        }
        rutaRepository.findEnCursoPorPatente(message.camionId()).ifPresentOrElse(ruta -> {
            ruta.actualizarPosicion(new Posicion(message.latitud(), message.longitud()));
            rutaRepository.save(ruta);
            UbicacionRutaDTO ubicacion = new UbicacionRutaDTO(ruta.getId(), ruta.getPatenteCamion(),
                    message.latitud(), message.longitud(), ruta.getUltimaActualizacion());
            messagingTemplate.convertAndSend(TOPIC_DASHBOARD, ubicacion);
            messagingTemplate.convertAndSend(TOPIC_RUTA + ruta.getId(), ubicacion);
            metricas.ubicacionRecibida("aplicada");
        }, () -> {
            LOGGER.debug("El camión {} no tiene una ruta en curso; se ignora su ubicación", message.camionId());
            metricas.ubicacionRecibida("sin_ruta");
        });
    }

    private boolean esValida(UbicacionCamionMessage message) {
        return message != null
                && message.camionId() != null && !message.camionId().isBlank()
                && message.latitud() != null && message.latitud() >= -90 && message.latitud() <= 90
                && message.longitud() != null && message.longitud() >= -180 && message.longitud() <= 180;
    }
}
