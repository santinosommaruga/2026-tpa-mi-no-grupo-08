package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.dtos.AltaDonanteRequest;
import ar.edu.utn.frba.ddsi.dtos.ImpactoDonanteDTO;
import ar.edu.utn.frba.ddsi.dtos.MetricasDonanteDTO;
import ar.edu.utn.frba.ddsi.dtos.MisionActualDTO;
import ar.edu.utn.frba.ddsi.services.DonanteIncentivosService;
import ar.edu.utn.frba.ddsi.services.ImpactoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/incentivos-service/donantes")
public class DonanteController {

    private final DonanteIncentivosService donanteService;
    private final ImpactoService impactoService;

    public DonanteController(DonanteIncentivosService donanteService, ImpactoService impactoService) {
        this.donanteService = donanteService;
        this.impactoService = impactoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void registrar(@RequestBody AltaDonanteRequest request) {
        donanteService.registrar(request);
    }

    @GetMapping("/{id}/metricas")
    public MetricasDonanteDTO metricas(@PathVariable Long id) {
        return donanteService.metricas(id);
    }

    // Panel de impacto del perfil: totales, organizaciones asistidas, posición en el ranking y evolución mensual
    @GetMapping("/{id}/impacto")
    public ImpactoDonanteDTO impacto(@PathVariable Long id) {
        return impactoService.impacto(id);
    }

    @GetMapping("/{id}/mision-actual")
    public MisionActualDTO misionActual(@PathVariable Long id) {
        return donanteService.misionActual(id);
    }

    @PutMapping("/{id}/insignias-visibles")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarVisibilidadInsignias(@PathVariable Long id, @RequestParam boolean visibles) {
        donanteService.cambiarVisibilidadInsignias(id, visibles);
    }
}
