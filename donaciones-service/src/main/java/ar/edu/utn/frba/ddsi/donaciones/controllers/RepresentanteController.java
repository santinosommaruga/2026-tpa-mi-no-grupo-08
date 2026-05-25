package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.RepresentanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/representantes")
@AllArgsConstructor
public class RepresentanteController {
    private final RepresentanteService representanteService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepresentanteResponse crearRepresentante(@RequestBody CreateRepresentanteRequest request) {
        return representanteService.crearRepresentante(request);
    }
}
