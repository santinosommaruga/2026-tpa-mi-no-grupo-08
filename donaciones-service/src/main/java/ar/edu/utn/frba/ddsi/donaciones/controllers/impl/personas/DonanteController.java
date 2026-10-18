package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.ColeccionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.tipo.DonantesSegunTipoJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.tipo.DonantesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/donantes")
@AllArgsConstructor
public class DonanteController{
    protected DonanteService service;
    /*
     * POST
     * */

    @PostMapping
    @PreAuthorize("hasAuthority('CREAR_DONANTE')")
    public DonanteResponse create(@RequestBody DonanteRequest request) {
        return service.create(request);
    }
    @PostMapping("/importacion")
    public ImportacionDonantesResponse importarDonantes(@RequestBody ImportacionDonantesRequest request) {
        return service.importarDonantes(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public ColeccionDonantesResponse findAll(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findAll(fechaInicio, fechaFin);
    }
    @GetMapping("/{idDonante}")
    public DonanteResponse findByID(@PathVariable Long idDonante) {
        return service.findByID(idDonante);
    }
    @GetMapping("/juridicos")
    public DonantesSegunTipoResponse findJuridicos() {
        return service.findByTipo(TipoDonante.JURIDICO.name());
    }
    @GetMapping(value = "/juridicos", params = "tipoJuridico")
    public DonantesSegunTipoJuridicoResponse findByTipoJuridico(@RequestParam(required = true) String tipoJuridico) {
        return service.findByTipoJuridico(tipoJuridico);
    }
    @GetMapping("/humanos")
    public DonantesSegunTipoResponse findHumanos() {
        return service.findByTipo(TipoDonante.HUMANO.name());
    }
    @GetMapping("/{idDonante}/donaciones")
    public DonacionesSegunDonanteResponse findDonaciones(@PathVariable Long idDonante,
                                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findDonaciones(idDonante, fechaInicio, fechaFin);
    }
    @GetMapping("/{idDonante}/representantes")
    public RepresentantesSegunDonanteResponse findRepresentantes(@PathVariable Long idDonante) {
        return service.findRepresentantes(idDonante);
    }
    @GetMapping("/{idDonante}/donaciones/segmentadas")
    public DonacionesSegmentadasSegunDonanteResponse findDonacionesSegmentadas(@PathVariable Long idDonante,
                                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findDonacionesSegmentadas(idDonante, fechaInicio, fechaFin);
    }

    /*
     * PUT
     * */

    @PutMapping("/{idDonante}")
    public DonanteResponse update(@PathVariable Long idDonante, @RequestBody DonanteRequest request) {
        return service.update(idDonante, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idDonante}")
    public void delete(@PathVariable Long idDonante) {
        service.delete(idDonante);
    }
}
