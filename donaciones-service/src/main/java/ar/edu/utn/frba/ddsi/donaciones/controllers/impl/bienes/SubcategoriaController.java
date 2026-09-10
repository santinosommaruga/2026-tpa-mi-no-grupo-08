package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SubcategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subcategorias")
@AllArgsConstructor
public class SubcategoriaController{
    protected SubcategoriaService service;

    /*
     * POST
     * */
    @PostMapping
    public SubcategoriaResponse create(@RequestBody SubcategoriaRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public List<SubcategoriaResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public SubcategoriaResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }

    @GetMapping("/{id}/bienes")
    public BienesSegunSubcategoriaResponse findBienes(@PathVariable Long id) {
        return service.findBienes(id);
    }
    @GetMapping("/{id}/necesidades")
    public NecesidadesSegunSubcategoriaResponse findNecesidades(@PathVariable Long id) {
        return service.findNecesidades(id);
    }
    @GetMapping("/{id}/donaciones-segmentadas")
    public DonacionesSegmentadasSegunSubcategoriaResponse findDonacionesSegmentadas(@PathVariable Long id) {
        return service.findDonacionesSegmentadas(id);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public SubcategoriaResponse update(@PathVariable Long id, @RequestBody SubcategoriaRequest request) {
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
