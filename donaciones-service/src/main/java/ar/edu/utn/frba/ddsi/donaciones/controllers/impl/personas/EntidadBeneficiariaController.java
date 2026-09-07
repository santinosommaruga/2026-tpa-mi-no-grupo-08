package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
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
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntidadBeneficiariaResponse create(@RequestBody EntidadBeneficiariaRequest request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<EntidadBeneficiariaResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EntidadBeneficiariaResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public EntidadBeneficiariaResponse update(@PathVariable Long id, @RequestBody EntidadBeneficiariaRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
