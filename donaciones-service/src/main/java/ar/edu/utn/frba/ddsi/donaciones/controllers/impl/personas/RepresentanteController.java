package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public List<RepresentanteResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public RepresentanteResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    /*
     * PUT
     * */
    @PutMapping("/{id}")
    public RepresentanteResponse update(@PathVariable Long id, @RequestBody RepresentanteRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
