package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.services.DonacionService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incentivos-service/donaciones")
public class DonacionController {

    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    //Cuando hay una donacion hace un post a este endpoint para calcular
    @PostMapping("/{id_donante}")
    public void calcularProgreso(@PathVariable Long id_donante) {
        donacionService.chequearEstadoMisionYCategoria(id_donante);
    }

}
