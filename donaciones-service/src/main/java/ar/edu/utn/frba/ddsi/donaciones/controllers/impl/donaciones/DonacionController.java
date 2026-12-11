package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ColeccionDonacionesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestasDashboardResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/donaciones")
@AllArgsConstructor
public class DonacionController{
    protected DonacionService service;

    /*
     * POST
     * */

    @PostMapping
    public DonacionResponse create(@RequestBody DonacionRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public ColeccionDonacionesResponse findAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
    ) {
        return service.findAll(fechaInicio, fechaFin);
    }

    @GetMapping("/{idDonacion}")
    public DonacionResponse findByID(@PathVariable Long idDonacion) {
        return service.findByID(idDonacion);
    }

    @GetMapping("/{idDonacion}/segmentadas")
    public DonacionesSegmentadasSegunDonacionResponse findDonacionesSegmentadas(@PathVariable Long idDonacion) {
        return service.findDonacionesSegmentadas(idDonacion);
    }

    /*
     * PUT
     * */

    @PutMapping("/{idDonacion}")
    public DonacionResponse update(@PathVariable Long idDonacion, @RequestBody DonacionRequest request) {
        return service.update(idDonacion, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idDonacion}")
    public void delete(@PathVariable Long idDonacion) {
        service.delete(idDonacion);
    }

    // TODO: Sacar este endpoint, iba en DonacionSegmentadaController.
    /*@PostMapping("/propuestas-asignacion")
    public PropuestasDashboardResponse generarTodasLasPropuestasDeAsignacion() {
        service.procesoMatchmaking();
        return service.obtenerPropuestasParaDashboard();
    }

    @GetMapping("/propuestas-asignacion")
    public PropuestasDashboardResponse findPropuestasDeAsignacion() {
       return service.obtenerPropuestasParaDashboard();
    }

    @PatchMapping("/propuestas-asignacion/{idPropuesta}")
    public void confirmarAsignacion(@PathVariable Long idPropuesta){
        service.asignarDonacionDePropuesta(idPropuesta);
    }*/
}
