package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.ColeccionNecesidadesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.CambioEstadoNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.CambioEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.estadoXNecesidad.NecesidadesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.necesidadXestado.EstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NecesidadService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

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
    @GetMapping("/{id}")
    public NecesidadResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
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
    @PutMapping("/{id}")
    public NecesidadResponse update(@PathVariable Long id, @RequestBody NecesidadRequest request) {
        return service.update(id, request);
    }

    /*
     * ESTADOS
     * */
    @PostMapping("/{id}/estado")
    public CambioEstadoNecesidadResponse updateEstadoSolicitud(@PathVariable Long id,
                                                               @RequestBody CambioEstadoNecesidadRequest request) {
        return service.cambioEstadoNecesidad(id, request);
    }
    @GetMapping("/{id}/estado")
    public EstadoNecesidadResponse getEstadoActual(@PathVariable Long id) {
        return service.getEstadoNecesidad(id);
    }
    @GetMapping("/{id}/historial-estados")
    public HistorialEstadoNecesidadResponse getHistorialEstados(@PathVariable Long id) {
        return service.getHistorialEstadosNecesidad(id);
    }
    /*
     * DELETE
     * */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
