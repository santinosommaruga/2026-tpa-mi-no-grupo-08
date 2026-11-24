package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.ImpactoDonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MetricasDonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MisionActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MisionCompletadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.RankingDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

// Le pega al servicio de incentivos
@Component
public class IncentivosClient extends ApiClient {
    private static final String BASE = "/incentivos-service";

    public IncentivosClient(@Value("${incentivos.service.url:http://localhost:8084}") String baseUrl) {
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

    // Calcula (o recalcula) el ranking de ese mes en el momento, sin esperar al proceso programado
    public RankingDTO calcularRanking(String mes) {
        return llamar(() -> http.post().uri(BASE + "/ranking?mes={mes}", mes).retrieve().body(RankingDTO.class));
    }

    public RankingDTO topTres(String mes) {
        return llamar(() -> http.get().uri(BASE + "/ranking/top-3/{mes}", mes).retrieve().body(RankingDTO.class));
    }

    // Donante

    public MetricasDonanteDTO metricas(Long idDonante) {
        return llamar(() -> http.get().uri(BASE + "/donantes/{id}/metricas", idDonante).retrieve().body(MetricasDonanteDTO.class));
    }

    public ImpactoDonanteDTO impacto(Long idDonante) {
        return llamar(() -> http.get().uri(BASE + "/donantes/{id}/impacto", idDonante).retrieve().body(ImpactoDonanteDTO.class));
    }

    // 404 si el donante no tiene una misión en curso
    public MisionActualDTO misionActual(Long idDonante) {
        return llamar(() -> http.get().uri(BASE + "/donantes/{id}/mision-actual", idDonante).retrieve().body(MisionActualDTO.class));
    }

    public List<MisionCompletadaDTO> misionesCompletadas(Long idDonante) {
        return llamar(() -> http.get().uri(BASE + "/misiones/{id}", idDonante).retrieve()
                .body(new ParameterizedTypeReference<List<MisionCompletadaDTO>>() {}));
    }

    // Vacía si el donante eligió no mostrar sus insignias
    public List<InsigniaDTO> insigniasVisibles(Long idDonante) {
        return llamar(() -> http.get().uri(BASE + "/insignias/{id}/visibles", idDonante).retrieve()
                .body(new ParameterizedTypeReference<List<InsigniaDTO>>() {}));
    }

    public void cambiarVisibilidadInsignias(Long idDonante, boolean visibles) {
        ejecutar(() -> http.put().uri(BASE + "/donantes/{id}/insignias-visibles?visibles={v}", idDonante, visibles)
                .retrieve().toBodilessEntity());
    }
}
