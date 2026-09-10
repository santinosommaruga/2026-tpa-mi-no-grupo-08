package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.HistorialEstadoEntregaDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.CambioEstadoDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.CambioEstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.HistorialEstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionSegmentadaService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/donaciones/segmentadas")
@AllArgsConstructor
public class DonacionSegmentadaController {
    protected DonacionSegmentadaService service;

    /*
     * POST
     * */

    @PostMapping
    public DonacionSegmentadaResponse create(@RequestBody DonacionSegmentadaRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public List<DonacionSegmentadaResponse> findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return service.findAll(fechaInicio, fechaFin);
    }
    @GetMapping("/{id}")
    public DonacionSegmentadaResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @GetMapping("/estados")
    public DonacionesSegmentadasSegunEstadoResponse findByEstado(@RequestParam(required = true) String estado,
                                                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByEstado(estado, fechaInicio, fechaFin);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public DonacionSegmentadaResponse update(@PathVariable Long id, @RequestBody DonacionSegmentadaRequest request) {
        return service.update(id, request);
    }

    /*
     * ESTADOS
     * */

    @PostMapping("/{id}/estado")
    public CambioEstadoDonacionSegmentadaResponse updateEstadoDonacionSegmentada(@PathVariable Long id,
                                                                                 @RequestBody CambioEstadoDonacionSegmentadaRequest request) {
        return service.cambioEstadoDonacionSegmentada(id, request);
    }
    @GetMapping("/{id}/estado")
    public EstadoDonacionSegmentadaResponse getEstadoActual(@PathVariable Long id) {
        return service.getEstadoDonacionSegmentada(id);
    }
    @GetMapping("/{id}/historial-estados")
    public HistorialEstadoDonacionSegmentadaResponse getHistorialEstados(@PathVariable Long id) {
        return service.getHistorialEstadosDonacionSegmentada(id);
    }
    @PostMapping("/{id}/entrega/estado")
    public CambioEstadoEntregaDonacionSegmentadaResponse updateEstadoEntregaDonacionSegmentada(@PathVariable Long id,
                                                                                               @RequestBody CambioEstadoEntregaDonacionSegmentadaRequest request) {
        return service.cambioEstadoEntregaDonacionSegmentada(id, request);
    }
    @GetMapping("/{id}/entrega/estado")
    public EstadoEntregaDonacionSegmentadaResponse getEstadoEntregaActual(@PathVariable Long id) {
        return service.getEstadoEntregaDonacionSegmentada(id);
    }
    @GetMapping("/{id}/entrega/historial-estados")
    public HistorialEstadoEntregaDonacionResponse getHistorialEstadosEntrega(@PathVariable Long id) {
        return service.getHistorialEstadosEntregaDonacionSegmentada(id);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
