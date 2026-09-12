package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.ColeccionSubcategoriasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SubcategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
    public ColeccionSubcategoriasResponse findAll() {
        return service.findAll();
    }
    @GetMapping("/{subcategoriaResponse}")
    public SubcategoriaResponse findByID(@PathVariable Long idSubcategoria) {
        return service.findByID(idSubcategoria);
    }

    @GetMapping("/{subcategoriaResponse}/bienes")
    public BienesSegunSubcategoriaResponse findBienes(@PathVariable Long idSubcategoria) {
        return service.findBienes(idSubcategoria);
    }
    @GetMapping("/{subcategoriaResponse}/necesidades")
    public NecesidadesSegunSubcategoriaResponse findNecesidades(@PathVariable Long idSubcategoria,
                                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findNecesidades(idSubcategoria, fechaInicio, fechaFin);
    }
    @GetMapping("/{subcategoriaResponse}/donaciones-segmentadas")
    public DonacionesSegmentadasSegunSubcategoriaResponse findDonacionesSegmentadas(@PathVariable Long idSubcategoria,
                                                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findDonacionesSegmentadas(idSubcategoria, fechaInicio, fechaFin);
    }

    /*
     * PUT
     * */

    @PutMapping("/{subcategoriaResponse}")
    public SubcategoriaResponse update(@PathVariable Long idSubcategoria, @RequestBody SubcategoriaRequest request) {
        return service.update(idSubcategoria, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{subcategoriaResponse}")
    public void delete(@PathVariable Long idSubcategoria) {
        service.delete(idSubcategoria);
    }
}
