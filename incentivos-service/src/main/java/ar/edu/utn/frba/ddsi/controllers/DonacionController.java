package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.services.DonacionService;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incentivos-service/donaciones")
public class DonacionController {

    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @PostMapping("/{id_donante}")
    public void obtenerInsigniasObtenidas(@PathVariable Long id_donante) {
        donacionService.chequearEstadoMisionYCategoria(id_donante);
    }

}
