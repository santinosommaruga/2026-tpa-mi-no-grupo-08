package ar.edu.utn.frba.ddsi.donaciones.services;

import java.util.List;

public interface GenericService<Domain, Request, Response> {
    Response create(Request request);
    Response update(Long id, Request request);
    List<Response> findAll();
    Response findByID(Long id);
    void delete(Long id);
    Response toResponse(Domain domain);
}
