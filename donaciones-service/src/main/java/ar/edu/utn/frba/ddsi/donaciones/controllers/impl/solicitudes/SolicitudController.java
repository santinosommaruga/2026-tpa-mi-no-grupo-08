package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.ColeccionSolicitudesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.SolicitudesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.EstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial.HistorialEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.SolicitudesSegunPlazoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.SolicitudesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SolicitudService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/solicitudes")
@AllArgsConstructor
public class SolicitudController{
    protected SolicitudService service;

    /*
    * POST
    * */

    @PostMapping
    public SolicitudResponse create(@RequestBody SolicitudRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public ColeccionSolicitudesResponse findAll(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findAll(fechaInicio, fechaFin);
    }
    @GetMapping("/{idSolicitud}")
    public SolicitudResponse findByID(@PathVariable Long idSolicitud) {
        return service.findByID(idSolicitud);
    }
    @GetMapping("/estados")
    public SolicitudesSegunEstadoResponse findByEstado(@RequestParam(required = true) String estado,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByEstado(estado, fechaInicio, fechaFin);
    }

    @GetMapping("/plazos")
    public SolicitudesSegunPlazoResponse findByPlazo(@RequestParam(required = true) String plazo,
                                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByPlazo(plazo, fechaInicio, fechaFin);
    }
    @GetMapping("/tipos")
    public SolicitudesSegunTipoResponse findByTipo(@RequestParam(required = true) String tipo,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByTipo(tipo, fechaInicio, fechaFin);
    }
    @GetMapping("/{idSolicitud}/necesidades")
    public NecesidadesSegunSolicitudResponse findNecesidades(@PathVariable Long idSolicitud) {
        return service.findNecesidades(idSolicitud);
    }

    /*
     * PUT
     * */

    @PutMapping("/{idSolicitud}")
    public SolicitudResponse update(@PathVariable Long idSolicitud, @RequestBody SolicitudRequest request) {
        return service.update(idSolicitud, request);
    }
    @PutMapping("/{idSolicitud}/plazo")
    public CambioPlazoSolicitudResponse updatePlazoSolicitud(@PathVariable Long idSolicitud, @RequestBody CambioPlazoSolicitudRequest request) {
        return service.cambioPlazoSolicitud(idSolicitud, request);
    }
    @PutMapping("/{idSolicitud}/tipo")
    public CambioTipoSolicitudResponse updateTipoSolicitud(@PathVariable Long idSolicitud, @RequestBody CambioTipoSolicitudRequest request) {
        return service.cambioTipoSolicitud(idSolicitud, request);
    }

    /*
    * ESTADOS
    * */

    @PostMapping("/{idSolicitud}/estado")
    public CambioEstadoSolicitudResponse updateEstadoSolicitud(@PathVariable Long idSolicitud,
                                                               @RequestBody CambioEstadoSolicitudRequest request) {
        return service.cambioEstadoSolicitud(idSolicitud, request);
    }
    @GetMapping("/{idSolicitud}/estado")
    public EstadoSolicitudResponse getEstadoActual(@PathVariable Long idSolicitud) {
        return service.getEstadoActualSolicitud(idSolicitud);
    }
    @GetMapping("/{idSolicitud}/historial-estados")
    public HistorialEstadoSolicitudResponse getHistorialEstados(@PathVariable Long idSolicitud) {
        return service.getHistorialEstadosSolicitud(idSolicitud);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idSolicitud}")
    public void delete(@PathVariable Long idSolicitud) {
        service.delete(idSolicitud);
    }

}