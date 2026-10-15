package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.RankingDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

// Cliente HTTP de incentivos-service
@Component
public class IncentivosClient extends ApiClient {
    private static final String BASE = "/incentivos-service";

    public IncentivosClient(@Value("${incentivos.service.url:http://localhost:8082}") String baseUrl) {
        super(baseUrl, "Incentivos");
    }

    // Meses que tienen ranking calculado, con formato "2026-09"
    public List<String> mesesConRanking() {
        return llamar(() -> http.get().uri(BASE + "/ranking").retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {}));
    }

    public RankingDTO ranking(String mes) {
        return llamar(() -> http.get().uri(BASE + "/ranking/{mes}", mes).retrieve().body(RankingDTO.class));
    }

    public RankingDTO topTres(String mes) {
        return llamar(() -> http.get().uri(BASE + "/ranking/top-3/{mes}", mes).retrieve().body(RankingDTO.class));
    }
}
