package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.ColeccionRepresentantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/representantes")
@AllArgsConstructor
public class RepresentanteController{
    protected RepresentanteService service;
    /*
     * POST
     * */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepresentanteResponse create(@RequestBody RepresentanteRequest request) {
        return service.create(request);
    }
    /*
     * GET
     * */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ColeccionRepresentantesResponse findAll() {
        return service.findAll();
    }
    @GetMapping("/{idRepresentante}")
    @ResponseStatus(HttpStatus.OK)
    public RepresentanteResponse findByID(@PathVariable Long idRepresentante) {
        return service.findByID(idRepresentante);
    }
    /*
     * PUT
     * */
    @PutMapping("/{idRepresentante}")
    public RepresentanteResponse update(@PathVariable Long idRepresentante, @RequestBody RepresentanteRequest request) {
        return service.update(idRepresentante, request);
    }
    @DeleteMapping("/{idRepresentante}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long idRepresentante) {
        service.delete(idRepresentante);
    }
}
