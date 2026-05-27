package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.dtos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InsigniaServiceImpl implements InsigniaService {
    private InsigniaRepository insigniaRepository;
    private MisionRepository misionRepository;
    private DonanteRepository donanteRepository;
    private CategoriaRepository categoriaRepository;

    private final RestClient flujoClient = RestClient.builder()
            .baseUrl("https://n8n.felipampin.com.ar")
            .defaultHeader("Content-Type", "application/json")
            .build();

    public InsigniaServiceImpl(InsigniaRepository insigniaRepository, MisionRepository misionRepository, DonanteRepository donanteRepository, CategoriaRepository categoriaRepository) {
        this.insigniaRepository = insigniaRepository;
        this.misionRepository = misionRepository;
        this.donanteRepository = donanteRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<Insignia> buscarInsigniasObtenidas(Long id){
        Donante donante = donanteRepository.findById(id);
        List<Mision> misiones = donante.getCategorias().stream().flatMap(categoria -> categoria.getMisiones().stream()).toList();
        List<Mision> misionesCompletadas = misiones.stream().filter(mision -> mision.getEstado() == EstadoMision.COMPLETADA).toList();

        return misionesCompletadas.stream().map(mision -> mision.getInsignia()).toList();

    }

    @Override
    @Async
    public void publicarInsignia(InsigniaDTO insignia) {
        try {
            flujoClient.post()
                    .uri("/webhook/difusion-insignias")
                    .body(insignia)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            System.err.println("Error publicando insignia: " + e.getMessage());
        }
    }

    public InsigniaDTO toDTO(Insignia insignia){
        return new InsigniaDTO(insignia.getId(), insignia.getImagen(), insignia.getTextoDescriptivo());
    }

}
