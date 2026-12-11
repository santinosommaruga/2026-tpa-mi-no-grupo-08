package ar.edu.utn.frba.ddsi.config.mqtt;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class MqttSubscriber implements ApplicationRunner, MqttCallbackExtended {
    private static final Logger LOGGER = LoggerFactory.getLogger(MqttSubscriber.class);

    private final MqttProperties properties;
    private final MqttConnectionManager connectionManager;
    private final MqttMessageDispatcher messageDispatcher;

    public MqttSubscriber(
            MqttProperties properties,
            MqttConnectionManager connectionManager,
            MqttMessageDispatcher messageDispatcher
    ) {
        this.properties = properties;
        this.connectionManager = connectionManager;
        this.messageDispatcher = messageDispatcher;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isEnabled()) {
            LOGGER.info("Cliente MQTT deshabilitado por configuracion");
            return;
        }

        try {
            connectionManager.connect(this);
        } catch (MqttException exception) {
            LOGGER.warn("No se pudo conectar el cliente MQTT al broker {}", properties.getBrokerUrl(), exception);
        }
    }

    @Override
    public void connectComplete(boolean reconnect, String serverUri) {
        LOGGER.info("Conexion MQTT {} con {}", reconnect ? "restablecida" : "establecida", serverUri);
        subscribeToConfiguredTopics();
    }

    @Override
    public void connectionLost(Throwable cause) {
        LOGGER.warn("Se perdio la conexion MQTT con el broker", cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        LOGGER.debug("Mensaje MQTT recibido en topico {} con {} bytes", topic, message.getPayload().length);
        messageDispatcher.dispatch(topic, message.getPayload());
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // Este servicio solo se suscribe a mensajes en este paso.
    }

    private void subscribeToConfiguredTopics() {
        if (properties.getTopics().isEmpty()) {
            LOGGER.info("No hay topicos MQTT configurados para suscripcion");
            return;
        }

        for (String topic : properties.getTopics()) {
            try {
                connectionManager.subscribe(topic, properties.getQos());
            } catch (MqttException exception) {
                LOGGER.warn("No se pudo suscribir el cliente MQTT al topico {}", topic, exception);
            }
        }
    }
}
