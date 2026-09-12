package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.ColeccionEntidadesBeneficiariasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.EntidadBeneficiariaService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/entidades-beneficiarias")
@AllArgsConstructor
public class EntidadBeneficiariaController{
    protected EntidadBeneficiariaService service;

    /*
     * POST
     * */

    @PostMapping
    public EntidadBeneficiariaResponse create(@RequestBody EntidadBeneficiariaRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public ColeccionEntidadesBeneficiariasResponse findAll() {
        return service.findAll();
    }
    @GetMapping("/{idEntidadBeneficiaria}")
    public EntidadBeneficiariaResponse findByID(@PathVariable Long idEntidadBeneficiaria) {
        return service.findByID(idEntidadBeneficiaria);
    }
    @GetMapping("/{idEntidadBeneficiaria}/solicitudes")
    public SolicitudesSegunEntidadBeneficiariaResponse findSolicitudes(@PathVariable Long idEntidadBeneficiaria,
                                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findSolicitudes(idEntidadBeneficiaria, fechaInicio, fechaFin);
    }
    @GetMapping("/{idEntidadBeneficiaria}/representantes")
    public RepresentantesSegunEntidadBeneficiariaResponse findRepresentantes(@PathVariable Long idEntidadBeneficiaria) {
        return service.findRepresentantes(idEntidadBeneficiaria);
    }

    /*
     * PUT
     * */

    @PutMapping("/{idEntidadBeneficiaria}")
    public EntidadBeneficiariaResponse update(@PathVariable Long idEntidadBeneficiaria, @RequestBody EntidadBeneficiariaRequest request) {
        return service.update(idEntidadBeneficiaria, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idEntidadBeneficiaria}")
    public void delete(@PathVariable Long idEntidadBeneficiaria) {
        service.delete(idEntidadBeneficiaria);
    }
}
