package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.UpdateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.RepresentanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<RepresentanteResponse> findAll() {
        return representanteService.findAll();
    }
    @GetMapping("/{idRepresentante}")
    @ResponseStatus(HttpStatus.FOUND)
    public RepresentanteResponse findByID(@PathVariable Long idRepresentante) {
        return representanteService.findByID(idRepresentante);
    }
    @PutMapping("/{idRepresentante}")
    public RepresentanteResponse actualizarRepresentante(@PathVariable Long idRepresentante, @RequestBody UpdateRepresentanteRequest request) {
        return representanteService.actualizarRepresentante(idRepresentante, request);
    }
    @DeleteMapping("/{idRepresentante}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long idRepresentante) {
        representanteService.deleteByID(idRepresentante);
    }
}
