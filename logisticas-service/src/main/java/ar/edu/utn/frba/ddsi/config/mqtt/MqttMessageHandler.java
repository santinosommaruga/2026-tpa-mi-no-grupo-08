package ar.edu.utn.frba.ddsi.config.mqtt;

public interface MqttMessageHandler<T> {
    String topic();

    Class<T> payloadType();

    void handle(T message);
}
