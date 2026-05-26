package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CreateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.UpdateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/necesidades")
@AllArgsConstructor
public class NecesidadController {
    private final NecesidadService necesidadService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NecesidadResponse crearNecesidad(@RequestBody CreateNecesidadRequest request) {
        return necesidadService.crearNecesidad(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<NecesidadResponse> findAll() {
        return necesidadService.findAll();
    }
    @GetMapping("/{idNecesidad}")
    @ResponseStatus(HttpStatus.FOUND)
    public NecesidadResponse findByID(@PathVariable Long idNecesidad) {
        return necesidadService.findByID(idNecesidad);
    }
    @PutMapping("/{idNecesidad}")
    public NecesidadResponse actualizarNecesidad(@PathVariable Long idNecesidad, @RequestBody UpdateNecesidadRequest request) {
        return necesidadService.actualizarNecesidad(idNecesidad, request);
    }
    @DeleteMapping("/{idNecesidad}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long idNecesidad) {
        necesidadService.deleteByID(idNecesidad);
    }
}
