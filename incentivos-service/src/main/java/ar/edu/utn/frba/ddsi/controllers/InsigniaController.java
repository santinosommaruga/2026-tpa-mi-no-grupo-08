package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.dtos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/incentivos-service/insignias")
public class InsigniaController {
    private final InsigniaService insigniaService;

    public InsigniaController(InsigniaService insigniaService) {
        this.insigniaService = insigniaService;
    }

    @GetMapping("/{id}")
    public List<InsigniaDTO> obtenerInsigniasObtenidas(@PathVariable Long id) {
        return insigniaService.buscarInsigniasObtenidas(id).stream().map(insignia -> toDTO(insignia)).toList();
    }

    @GetMapping("/{id}/visibles")
    public List<InsigniaDTO> obtenerInsigniasVisibles(@PathVariable Long id) {
        return insigniaService.buscarInsigniasVisibles(id).stream().map(insignia -> toDTO(insignia)).toList();
    }

    public InsigniaDTO toDTO(Insignia insignia){
        return new InsigniaDTO(insignia.getId(), insignia.getNombre(),insignia.getImagen(), insignia.getTextoDescriptivo());
    }

    public Insignia toInsignia(InsigniaDTO insigniaDTO){
        return new Insignia(insigniaDTO.id(), insigniaDTO.nombre(), insigniaDTO.imagen(), insigniaDTO.textoDescriptivo());
    }


}
