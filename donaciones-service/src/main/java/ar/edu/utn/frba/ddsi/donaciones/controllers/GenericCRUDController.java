package ar.edu.utn.frba.ddsi.donaciones.controllers;

import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface GenericCRUDController<Request, Response> {
    public Response create(@RequestBody Request request);
    public List<Response> findAll();
    public Response findByID(@PathVariable Long id);
    public Response update(@PathVariable Long id, @RequestBody Request request);
    public void delete(@PathVariable Long id);
}
