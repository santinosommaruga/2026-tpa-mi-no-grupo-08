package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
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
    private InsigniaRepository insigniaRepository;
    private MisionRepository misionRepository;
    private DonanteRepository donanteRepository;
    private CategoriaRepository categoriaRepository;

    private final RestClient flujoClient;

    public InsigniaServiceImpl(InsigniaRepository insigniaRepository, MisionRepository misionRepository, DonanteRepository donanteRepository, CategoriaRepository categoriaRepository, @Value("${incentivos.n8n.base-url}") String n8nBaseUrl) {
        this.insigniaRepository = insigniaRepository;
        this.misionRepository = misionRepository;
        this.donanteRepository = donanteRepository;
        this.categoriaRepository = categoriaRepository;
        this.flujoClient = RestClient.builder()
                .baseUrl(n8nBaseUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override

    @Transactional(readOnly = true)
    public List<Insignia> buscarInsigniasObtenidas(Long id){
        Donante donante = donanteRepository.findById(id);
        List<Mision> misiones = donante.getCategorias().stream().flatMap(categoria -> categoria.getMisiones().stream()).toList();
        List<Mision> misionesCompletadas = misiones.stream().filter(mision -> mision.getEstado() == EstadoMision.COMPLETADA).toList();

        return misionesCompletadas.stream().map(mision -> mision.getInsignia()).toList();

    }

    @Override
    @Async
    public void publicarInsignia(Insignia insignia) {
        try {
            flujoClient.post()
                    .uri("/webhook/difusion-insignias")
                    .body(insignia)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            LOGGER.warn("Error publicando insignia: {}", e.getMessage());
        }
    }


}
