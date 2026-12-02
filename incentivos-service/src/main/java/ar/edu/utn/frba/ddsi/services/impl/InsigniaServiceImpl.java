package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.dtos.DifusionInsigniaRequest;
import ar.edu.utn.frba.ddsi.observabilidad.MetricasIncentivos;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class InsigniaServiceImpl implements InsigniaService {
    private static final Logger LOGGER = LoggerFactory.getLogger(InsigniaServiceImpl.class);
    private final InsigniaRepository insigniaRepository;
    private final DonanteRepository donanteRepository;

    private final RestClient flujoClient;
    private final MetricasIncentivos metricas;

    // El RestClient.Builder de Spring ya viene con la observación configurada: la llamada a n8n queda en la traza
    public InsigniaServiceImpl(InsigniaRepository insigniaRepository, DonanteRepository donanteRepository,
                               @Value("${incentivos.n8n.base-url}") String n8nBaseUrl,
                               RestClient.Builder restClientBuilder, MetricasIncentivos metricas) {
        this.insigniaRepository = insigniaRepository;
        this.donanteRepository = donanteRepository;
        this.flujoClient = restClientBuilder
                .baseUrl(n8nBaseUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
        this.metricas = metricas;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Insignia> buscarInsigniasObtenidas(Long id){
        donanteRepository.findById(id);
        return insigniaRepository.buscarInsigniasObtenidas(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Insignia> buscarInsigniasVisibles(Long id) {
        Donante donante = donanteRepository.findById(id);
        if (!Boolean.TRUE.equals(donante.getInsigniasVisibles())) {
            return List.of();
        }
        return insigniaRepository.buscarInsigniasObtenidas(id);
    }

    @Override
    @Async
    public void publicarInsignia(String nombreUsuario, Insignia insignia) {
        if (insignia == null) {
            LOGGER.warn("La mision completada por {} no tiene insignia; no se publica", nombreUsuario);
            return;
        }
        try {
            flujoClient.post()
                    .uri("/webhook/difusion-insignias")
                    .body(new DifusionInsigniaRequest(nombreUsuario, insignia.getId(), insignia.getNombre(),
                            insignia.getImagen(), insignia.getTextoDescriptivo()))
                    .retrieve()
                    .toBodilessEntity();
            LOGGER.info("Insignia {} de {} enviada a difusión", insignia.getNombre(), nombreUsuario);
            metricas.insigniaDifundida("ok");
        } catch (Exception e) {
            LOGGER.warn("Error publicando insignia: {}", e.getMessage());
            metricas.insigniaDifundida("error");
        }
    }
}
