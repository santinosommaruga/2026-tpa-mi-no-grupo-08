package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.CreateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.UpdateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.SolicitudService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/solicitudes")
@AllArgsConstructor
public class SolicitudController {
    private final SolicitudService solicitudService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudResponse crearSolicitud(@RequestBody CreateSolicitudRequest request) {
        return solicitudService.crearSolicitud(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<SolicitudResponse> findAll() {
        return solicitudService.findAll();
    }
    @GetMapping("/{idSolicitud}")
    @ResponseStatus(HttpStatus.FOUND)
    public SolicitudResponse findByID(@PathVariable Long idSolicitud) {
        return solicitudService.findByID(idSolicitud);
    }
    @PutMapping("/{idSolicitud}")
    public SolicitudResponse actualizarSolicitud(@PathVariable Long idSolicitud, @RequestBody UpdateSolicitudRequest request) {
        return solicitudService.actualizarSolicitud(idSolicitud, request);
    }
    @DeleteMapping("/{idSolicitud}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long idSolicitud) {
        solicitudService.deleteByID(idSolicitud);
    }
}