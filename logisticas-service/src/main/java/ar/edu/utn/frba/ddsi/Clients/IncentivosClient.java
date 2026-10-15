package ar.edu.utn.frba.ddsi.Clients;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class IncentivosClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(IncentivosClient.class);

    private final RestClient http;

    public IncentivosClient(@Value("${incentivos.base-url}") String baseUrl) {
        this.http = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void donacionEntregada(Long donanteId) {
        try {
            http.post()
                    .uri("/incentivos-service/donaciones/{id}", donanteId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            LOGGER.warn("Error notificando a incentivos por el donante {}: {}", donanteId, e.getMessage());
        }
    }
}
