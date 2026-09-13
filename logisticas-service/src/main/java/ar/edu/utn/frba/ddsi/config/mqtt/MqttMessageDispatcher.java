package ar.edu.utn.frba.ddsi.config.mqtt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MqttMessageDispatcher {
    private static final Logger LOGGER = LoggerFactory.getLogger(MqttMessageDispatcher.class);

    private final JsonMqttMessageConverter converter;
    private final Map<String, MqttMessageHandler<?>> handlersByTopic;

    public MqttMessageDispatcher(JsonMqttMessageConverter converter, List<MqttMessageHandler<?>> handlers) {
        this.converter = converter;
        this.handlersByTopic = handlers.stream()
                .collect(Collectors.toMap(MqttMessageHandler::topic, Function.identity()));
    }

    public void dispatch(String topic, byte[] payload) {
        MqttMessageHandler<?> handler = handlersByTopic.get(topic);

        if (handler == null) {
            LOGGER.warn("No hay handler MQTT registrado para el topico {}", topic);
            return;
        }

        dispatchToHandler(handler, payload);
    }

    private <T> void dispatchToHandler(MqttMessageHandler<T> handler, byte[] payload) {
        try {
            T message = converter.fromJson(payload, handler.payloadType());
            handler.handle(message);
        } catch (IOException exception) {
            LOGGER.warn("No se pudo deserializar mensaje MQTT del topico {}", handler.topic(), exception);
        } catch (RuntimeException exception) {
            LOGGER.error("Error procesando mensaje MQTT del topico {}", handler.topic(), exception);
        }
    }
}
