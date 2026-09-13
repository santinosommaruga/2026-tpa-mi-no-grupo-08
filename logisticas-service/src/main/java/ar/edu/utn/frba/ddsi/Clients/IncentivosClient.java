package ar.edu.utn.frba.ddsi.Clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class IncentivosClient {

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
            System.err.println("Error notificando a incentivos: " + e.getMessage());
        }
    }
}