package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.CategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@AllArgsConstructor
public class CategoriaController{
    protected CategoriaService service;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse create(@RequestBody CategoriaRequest request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<CategoriaResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoriaResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public CategoriaResponse update(@PathVariable Long id, @RequestBody CategoriaRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
