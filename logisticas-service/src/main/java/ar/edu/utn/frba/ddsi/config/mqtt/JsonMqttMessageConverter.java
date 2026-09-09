package ar.edu.utn.frba.ddsi.config.mqtt;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class JsonMqttMessageConverter {
    private final ObjectMapper objectMapper;

    public JsonMqttMessageConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public <T> T fromJson(byte[] payload, Class<T> payloadType) throws IOException {
        return objectMapper.readValue(payload, payloadType);
    }
}
