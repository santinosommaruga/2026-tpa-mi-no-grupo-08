package ar.edu.utn.frba.ddsi.controllers;


import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.services.MisionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incentivos-service/misiones")
public class MisionController {
    private final MisionService misionService;

    public MisionController(MisionService misionService) {
        this.misionService = misionService;
    }

    @GetMapping("/{id}")
    public List<Mision> obtenerMisionesCompletadas(@PathVariable Long id) {
        return misionService.buscarMisionesCompletadas(id);
    }

}
