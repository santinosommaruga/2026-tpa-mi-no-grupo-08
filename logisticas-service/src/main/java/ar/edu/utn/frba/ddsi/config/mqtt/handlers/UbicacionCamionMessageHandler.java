package ar.edu.utn.frba.ddsi.config.mqtt.handlers;

import ar.edu.utn.frba.ddsi.Services.UbicacionService;
import ar.edu.utn.frba.ddsi.config.mqtt.MqttMessageHandler;
import ar.edu.utn.frba.ddsi.dto.UbicacionCamionMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class UbicacionCamionMessageHandler implements MqttMessageHandler<UbicacionCamionMessage> {
    private static final Logger LOGGER = LoggerFactory.getLogger(UbicacionCamionMessageHandler.class);
    private static final String TOPIC = "logistica/infoCamion";
    private final UbicacionService ubicacionService;

    public UbicacionCamionMessageHandler(UbicacionService ubicacionService) {
        this.ubicacionService = ubicacionService;
    }

    @Override
    public String topic() {
        return TOPIC;
    }

    @Override
    public Class<UbicacionCamionMessage> payloadType() {
        return UbicacionCamionMessage.class;
    }

    @Override
    public void handle(UbicacionCamionMessage message) {

        LOGGER.debug(
                "Ubicacion de camion recibida. camionId={}, latitud={}, longitud={}",
                message.camionId(),
                message.latitud(),
                message.longitud()
        );
        ubicacionService.procesarNuevaUbicacion(message);
    }
}
