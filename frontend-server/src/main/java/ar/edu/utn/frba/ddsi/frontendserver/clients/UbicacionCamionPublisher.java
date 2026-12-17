package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class UbicacionCamionPublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(UbicacionCamionPublisher.class);
    private static final int QOS = 0;

    private final String brokerUrl;
    private final String topico;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MqttClient cliente;

    public UbicacionCamionPublisher(@Value("${mqtt.broker-url:tcp://localhost:1883}") String brokerUrl,
                                    @Value("${mqtt.topico-ubicacion:logistica/infoCamion}") String topico) {
        this.brokerUrl = brokerUrl;
        this.topico = topico;
    }

    public void publicar(String patente, double latitud, double longitud) {
        try {
            byte[] mensaje = objectMapper.writeValueAsBytes(
                    Map.of("camionId", patente, "latitud", latitud, "longitud", longitud));
            MqttMessage mqttMessage = new MqttMessage(mensaje);
            mqttMessage.setQos(QOS);
            conectado().publish(topico, mqttMessage);
        } catch (MqttException | JsonProcessingException e) {
            LOGGER.warn("No se pudo publicar la ubicación del camión {}: {}", patente, e.getMessage());
            throw new ServicioNoDisponibleException("ubicación");
        }
    }

    private synchronized MqttClient conectado() throws MqttException {
        if (cliente == null) {
            cliente = new MqttClient(brokerUrl, "frontend-server-" + UUID.randomUUID(), new MemoryPersistence());
        }
        if (!cliente.isConnected()) {
            MqttConnectOptions opciones = new MqttConnectOptions();
            opciones.setCleanSession(true);
            opciones.setAutomaticReconnect(true);
            opciones.setConnectionTimeout(5);
            cliente.connect(opciones);
            LOGGER.info("Conectado al broker MQTT {} para publicar ubicaciones", brokerUrl);
        }
        return cliente;
    }

    @PreDestroy
    public synchronized void cerrar() {
        if (cliente == null) {
            return;
        }
        try {
            if (cliente.isConnected()) {
                cliente.disconnect();
            }
            cliente.close();
        } catch (MqttException e) {
            LOGGER.warn("No se pudo cerrar el cliente MQTT", e);
        }
    }
}
