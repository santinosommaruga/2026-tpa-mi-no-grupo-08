package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.HojaDeRutaDTO;
import ar.edu.utn.frba.ddsi.Services.ChoferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/logisticas-service/choferes")
public class ChoferController {

    private final ChoferService choferService;

    public ChoferController(ChoferService choferService) {
        this.choferService = choferService;
    }

    @GetMapping("/{idChofer}/ruta")
    public HojaDeRutaDTO hojaDeRuta(@PathVariable Long idChofer) {
        return choferService.hojaDeRuta(idChofer);
    }
}