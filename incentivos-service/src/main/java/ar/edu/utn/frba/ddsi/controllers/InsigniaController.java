package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incentivos-service/insignias")
public class InsigniaController {
    private final InsigniaService insigniaService;

    public InsigniaController(InsigniaService insigniaService) {
        this.insigniaService = insigniaService;
    }

    @GetMapping("/{id}")
    public List<Insignia> obtenerInsigniasObtenidas(@PathVariable Long id) {
        return insigniaService.buscarInsigniasObtenidas(id);
    }
}
