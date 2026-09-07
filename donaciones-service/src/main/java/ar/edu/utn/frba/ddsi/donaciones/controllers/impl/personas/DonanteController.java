package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donantes")
@AllArgsConstructor
public class DonanteController{
    protected DonanteService service;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse create(@RequestBody DonanteRequest request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DonanteResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DonanteResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public DonanteResponse update(@PathVariable Long id, @RequestBody DonanteRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
