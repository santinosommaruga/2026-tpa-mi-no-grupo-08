package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.EntidadBeneficiariaService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/entidades-beneficiarias")
@AllArgsConstructor
public class EntidadBeneficiariaController{
    protected EntidadBeneficiariaService service;

    /*
     * POST
     * */

    @PostMapping
    public EntidadBeneficiariaResponse create(@RequestBody EntidadBeneficiariaRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public List<EntidadBeneficiariaResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public EntidadBeneficiariaResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @GetMapping("/{id}/solicitudes")
    public SolicitudesSegunEntidadBeneficiariaResponse findSolicitudes(@PathVariable Long id) {
        return service.findSolicitudes(id);
    }
    @GetMapping("/{id}/representantes")
    public RepresentantesSegunEntidadBeneficiariaResponse findRepresentantes(@PathVariable Long id) {
        return service.findRepresentantes(id);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public EntidadBeneficiariaResponse update(@PathVariable Long id, @RequestBody EntidadBeneficiariaRequest request) {
        return service.update(id, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
