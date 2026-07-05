package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete;

import ar.edu.utn.frba.ddsi.donaciones.controllers.GenericCRUDController;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public abstract class GenericCRUDControllerImpl<Service extends GenericService<?, Request, Response>, Request, Response> implements GenericCRUDController<Request, Response> {
    protected Service service;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response create(@RequestBody Request request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Response> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Response findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public Response update(@PathVariable Long id, @RequestBody Request request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
