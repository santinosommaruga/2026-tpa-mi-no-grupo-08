package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.ColeccionNecesidadesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.RecepcionNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.CambioEstadoNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.CambioEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.EstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.NecesidadesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NecesidadService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/necesidades")
@AllArgsConstructor
public class NecesidadController{
    protected NecesidadService service;

    /*
    * POST
    * */
    @PostMapping
    public NecesidadResponse create(@RequestBody NecesidadRequest request) {
        return service.create(request);
    }
    /*
     * GET
     * */
    @GetMapping
    public ColeccionNecesidadesResponse findAll(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate fechaInicio,
    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findAll(fechaInicio, fechaFin);
    }
    @GetMapping("/{idNecesidad}")
    public NecesidadResponse findByID(@PathVariable Long idNecesidad) {
        return service.findByID(idNecesidad);
    }
    @GetMapping("/estados")
    public NecesidadesSegunEstadoResponse findByEstado(@RequestParam(required = true) String estado,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByEstado(estado, fechaInicio, fechaFin);
    }
    /*
     * PUT
     * */
    @PutMapping("/{idNecesidad}")
    public NecesidadResponse update(@PathVariable Long idNecesidad, @RequestBody NecesidadRequest request) {
        return service.update(idNecesidad, request);
    }

    /*
     * ESTADOS
     * */
    @PostMapping("/{idNecesidad}/estado")
    public CambioEstadoNecesidadResponse updateEstadoNecesidad(@PathVariable Long idNecesidad,
                                                               @RequestBody CambioEstadoNecesidadRequest request) {
        return service.cambioEstadoNecesidad(idNecesidad, request);
    }
    @GetMapping("/{idNecesidad}/estado")
    public EstadoNecesidadResponse getEstadoActual(@PathVariable Long idNecesidad) {
        return service.getEstadoActualNecesidad(idNecesidad);
    }
    @GetMapping("/{idNecesidad}/historial-estados")
    public HistorialEstadoNecesidadResponse getHistorialEstados(@PathVariable Long idNecesidad) {
        return service.getHistorialEstadosNecesidad(idNecesidad);
    }

    @PostMapping("/{idNecesidad}/recepcion")
    public NecesidadResponse registrarRecepcion(@PathVariable Long idNecesidad,
                                                @RequestBody RecepcionNecesidadRequest request) {
        return service.registrarRecepcion(idNecesidad, request.cantidadRecibida());
    }

    // forzar=true simula que pasaron 10 años, sirve para la demo
    @PostMapping("/renovacion")
    public java.util.Map<String, Integer> renovar(@RequestParam(defaultValue = "false") boolean forzar) {
        LocalDate hoy = forzar ? LocalDate.now().plusYears(10) : LocalDate.now();
        return java.util.Map.of("renovadas", service.renovarNecesidadesRecurrentes(hoy));
    }

    /*
     * DELETE
     * */
    @DeleteMapping("/{idNecesidad}")
    public void delete(@PathVariable Long idNecesidad) {
        service.delete(idNecesidad);
    }
}
