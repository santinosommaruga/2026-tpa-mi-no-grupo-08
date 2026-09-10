package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public List<DonacionResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public DonacionResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }

    @GetMapping("/{id}/segmentadas")
    public DonacionesSegmentadasSegunDonacionResponse findDonacionesSegmentadas(@PathVariable Long id) {
        return service.findDonacionesSegmentadas(id);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public DonacionResponse update(@PathVariable Long id, @RequestBody DonacionRequest request) {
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
