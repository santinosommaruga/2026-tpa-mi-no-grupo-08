package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestasDashboardResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.ColeccionDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunEstadoEntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.HistorialEstadoEntregaDonacionSegmentadaResponse;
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

    @PostMapping("/propuestas-asignacion")
    public PropuestasDashboardResponse generarTodasLasPropuestasDeAsignacion() {
        service.procesoMatchmaking();
        return service.obtenerPropuestasParaDashboard();
    }

    /*
     * GET
     * */

    @GetMapping
    public ColeccionDonacionSegmentadaResponse findAll(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findAll(fechaInicio, fechaFin);
    }
    @GetMapping("/{idDonacionSegmentada}")
    public DonacionSegmentadaResponse findByID(@PathVariable Long idDonacionSegmentada) {
        return service.findByID(idDonacionSegmentada);
    }
    @GetMapping("/estados")
    public DonacionesSegmentadasSegunEstadoResponse findByEstado(@RequestParam(required = true) String estado,
                                                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByEstado(estado, fechaInicio, fechaFin);
    }
    @GetMapping("/entregas")
    public DonacionesSegmentadasSegunEstadoEntregaResponse findByEstadoEntrega(@RequestParam(required = true) String estado,
                                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findByEstadoEntrega(estado, fechaInicio, fechaFin);
    }

    // Sin parámetros devuelve todas las pendientes (compatibilidad). Con pagina/tamanio devuelve solo esa página
    @GetMapping("/propuestas-asignacion")
    public PropuestasDashboardResponse findPropuestasDeAsignacion(@RequestParam(required = false) Integer pagina,
                                                                  @RequestParam(required = false) Integer tamanio) {
        if (pagina == null && tamanio == null) {
            return service.obtenerPropuestasParaDashboard();
        }
        return service.obtenerPropuestasParaDashboard(pagina != null ? pagina : 0, tamanio != null ? tamanio : 10);
    }

    @PatchMapping("/propuestas-asignacion/{idPropuesta}")
    public void confirmarAsignacion(@PathVariable Long idPropuesta){
        service.asignarDonacionDePropuesta(idPropuesta);
    }

    /*
     * ESTADOS
     * */

    @PostMapping("/{idDonacionSegmentada}/estado")
    public CambioEstadoDonacionSegmentadaResponse updateEstadoDonacionSegmentada(@PathVariable Long idDonacionSegmentada,
                                                                                 @RequestBody CambioEstadoDonacionSegmentadaRequest request) {
        return service.cambioEstadoDonacionSegmentada(idDonacionSegmentada, request);
    }
    @GetMapping("/{idDonacionSegmentada}/estado")
    public EstadoDonacionSegmentadaResponse getEstadoActual(@PathVariable Long idDonacionSegmentada) {
        return service.getEstadoActualDonacionSegmentada(idDonacionSegmentada);
    }
    @GetMapping("/{idDonacionSegmentada}/historial-estados")
    public HistorialEstadoDonacionSegmentadaResponse getHistorialEstados(@PathVariable Long idDonacionSegmentada) {
        return service.getHistorialEstadosDonacionSegmentada(idDonacionSegmentada);
    }
    @PostMapping("/{idDonacionSegmentada}/entrega/estado")
    public CambioEstadoEntregaDonacionSegmentadaResponse updateEstadoEntregaDonacionSegmentada(@PathVariable Long idDonacionSegmentada,
                                                                                               @RequestBody CambioEstadoEntregaDonacionSegmentadaRequest request) {
        return service.cambioEstadoEntregaDonacionSegmentada(idDonacionSegmentada, request);
    }
    @GetMapping("/{idDonacionSegmentada}/entrega/estado")
    public EstadoEntregaDonacionSegmentadaResponse getEstadoEntregaActual(@PathVariable Long idDonacionSegmentada) {
        return service.getEstadoEntregaActualDonacionSegmentada(idDonacionSegmentada);
    }
    @GetMapping("/{idDonacionSegmentada}/entrega/historial-estados")
    public HistorialEstadoEntregaDonacionSegmentadaResponse getHistorialEstadosEntrega(@PathVariable Long idDonacionSegmentada) {
        return service.getHistorialEstadosEntregaDonacionSegmentada(idDonacionSegmentada);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idDonacionSegmentada}")
    public void delete(@PathVariable Long idDonacionSegmentada) {
        service.delete(idDonacionSegmentada);
    }
}
