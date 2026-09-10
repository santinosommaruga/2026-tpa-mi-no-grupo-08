package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.tipo.DonantesSegunTipoJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.tipo.DonantesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donantes")
@AllArgsConstructor
public class DonanteController{
    protected DonanteService service;
    /*
     * POST
     * */

    @PostMapping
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
    public List<DonanteResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public DonanteResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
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
    @GetMapping("/{id}/donaciones")
    public DonacionesSegunDonanteResponse findDonaciones(@PathVariable Long id) {
        return service.findDonaciones(id);
    }
    @GetMapping("/{id}/representantes")
    public RepresentantesSegunDonanteResponse findRepresentantes(@PathVariable Long id) {
        return service.findRepresentantes(id);
    }
    @GetMapping("/{id}/donaciones/segmentadas")
    public DonacionesSegmentadasSegunDonanteResponse findDonacionesSegmentadas(@PathVariable Long id) {
        return service.findDonacionesSegmentadas(id);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public DonanteResponse update(@PathVariable Long id, @RequestBody DonanteRequest request) {
        return service.update(id, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
