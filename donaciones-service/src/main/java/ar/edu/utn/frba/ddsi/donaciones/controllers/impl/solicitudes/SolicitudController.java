package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.ColeccionSolicitudesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.estadoXsolicitud.SolicitudesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.solicitudXestado.EstadoSolicitudResponse;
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
import org.springframework.http.HttpStatus;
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
    @GetMapping("/{id}")
    public SolicitudResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @GetMapping("/estados")
    public SolicitudesSegunEstadoResponse findByEstado(@RequestParam(required = true) String estado,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByEstado(estado, fechaInicio, fechaFin);
    }

    @GetMapping("/plazos")
    public SolicitudesSegunPlazoResponse findByPlazo(@RequestParam(required = true) String plazo) {
        return service.findByPlazo(plazo);
    }
    @GetMapping("/tipos")
    public SolicitudesSegunTipoResponse findByTipo(@RequestParam(required = true) String tipo) {
        return service.findByTipo(tipo);
    }
    @GetMapping("/{id}/necesidades")
    public NecesidadesSegunSolicitudResponse findNecesidades(@PathVariable Long id) {
        return service.findNecesidades(id);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public SolicitudResponse update(@PathVariable Long id, @RequestBody SolicitudRequest request) {
        return service.update(id, request);
    }
    @PutMapping("/{id}/plazo")
    public CambioPlazoSolicitudResponse updatePlazoSolicitud(@PathVariable Long id, @RequestBody CambioPlazoSolicitudRequest request) {
        return service.cambioPlazoSolicitud(id, request);
    }
    @PutMapping("/{id}/tipo")
    public CambioTipoSolicitudResponse updateTipoSolicitud(@PathVariable Long id, @RequestBody CambioTipoSolicitudRequest request) {
        return service.cambioTipoSolicitud(id, request);
    }

    /*
    * ESTADOS
    * */

    @PostMapping("/{id}/estado")
    public CambioEstadoSolicitudResponse updateEstadoSolicitud(@PathVariable Long id,
                                                               @RequestBody CambioEstadoSolicitudRequest request) {
        return service.cambioEstadoSolicitud(id, request);
    }
    @GetMapping("/{id}/estado")
    public EstadoSolicitudResponse getEstadoActual(@PathVariable Long id) {
        return service.getEstadoSolicitud(id);
    }
    @GetMapping("/{id}/historial-estados")
    public HistorialEstadoSolicitudResponse getHistorialEstados(@PathVariable Long id) {
        return service.getHistorialEstadosSolicitud(id);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}