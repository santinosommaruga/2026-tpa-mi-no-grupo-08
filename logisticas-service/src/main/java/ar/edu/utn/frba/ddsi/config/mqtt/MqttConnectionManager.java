package ar.edu.utn.frba.ddsi.config.mqtt;

import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MqttConnectionManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(MqttConnectionManager.class);

    private final MqttProperties properties;
    private MqttClient client;

    public MqttConnectionManager(MqttProperties properties) {
        this.properties = properties;
    }

    public synchronized void connect(MqttCallback callback) throws MqttException {
        if (isConnected()) {
            return;
        }

        client = new MqttClient(
                properties.getBrokerUrl(),
                properties.getClientId(),
                new MemoryPersistence()
        );
        client.setCallback(callback);
        client.connect(createConnectOptions());

        LOGGER.info("Cliente MQTT conectado al broker {} con clientId {}", properties.getBrokerUrl(),
                properties.getClientId());
    }

    public synchronized void subscribe(String topic, int qos) throws MqttException {
        if (!isConnected()) {
            throw new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        }

        client.subscribe(topic, qos);
        LOGGER.info("Cliente MQTT suscripto al topico {} con QoS {}", topic, qos);
    }

    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    @PreDestroy
    public synchronized void disconnect() {
        if (client == null) {
            return;
        }

        try {
            if (client.isConnected()) {
                client.disconnect();
                LOGGER.info("Cliente MQTT desconectado del broker");
            }
            client.close();
        } catch (MqttException exception) {
            LOGGER.warn("No se pudo cerrar correctamente el cliente MQTT", exception);
        }
    }

    private MqttConnectOptions createConnectOptions() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(properties.isCleanSession());
        options.setAutomaticReconnect(properties.isAutomaticReconnect());
        options.setConnectionTimeout(properties.getConnectionTimeoutSeconds());
        options.setKeepAliveInterval(properties.getKeepAliveSeconds());

        if (properties.getUsername() != null && !properties.getUsername().isBlank()) {
            options.setUserName(properties.getUsername());
        }

        if (properties.getPassword() != null && !properties.getPassword().isBlank()) {
            options.setPassword(properties.getPassword().toCharArray());
        }

        return options;
    }
}
