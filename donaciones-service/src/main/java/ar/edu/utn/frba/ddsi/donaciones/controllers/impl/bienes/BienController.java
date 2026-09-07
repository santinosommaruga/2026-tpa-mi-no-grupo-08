package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bienes")
@AllArgsConstructor
public class BienController{
    protected BienService service;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BienResponse create(@RequestBody BienRequest request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<BienResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public BienResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public BienResponse update(@PathVariable Long id, @RequestBody BienRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
