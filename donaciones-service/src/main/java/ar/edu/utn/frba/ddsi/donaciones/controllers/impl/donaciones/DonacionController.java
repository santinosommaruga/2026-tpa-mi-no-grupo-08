package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones")
@AllArgsConstructor
public class DonacionController{
    protected DonacionService service;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonacionResponse create(@RequestBody DonacionRequest request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DonacionResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DonacionResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public DonacionResponse update(@PathVariable Long id, @RequestBody DonacionRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/propuestas-asignacion")
    @ResponseStatus(HttpStatus.CREATED)
    public void generarTodasLasPropuestasDeAsignacion() {
        service.procesoMatchmaking();
    }
    
    @PatchMapping("/propuestas-asignacion/{idPropuesta}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void confirmarAsignacion(@PathVariable Long idPropuesta){
        service.asignarDonacionDePropuesta(idPropuesta);
    }
}
