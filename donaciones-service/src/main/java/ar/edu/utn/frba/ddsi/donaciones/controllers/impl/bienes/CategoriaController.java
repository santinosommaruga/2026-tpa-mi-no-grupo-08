package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.CategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@AllArgsConstructor
public class CategoriaController{
    protected CategoriaService service;

    /*
     * POST
     * */

    @PostMapping
    public CategoriaResponse create(@RequestBody CategoriaRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public List<CategoriaResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public CategoriaResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }

    @GetMapping("/{id}/subcategorias")
    public SubcategoriasSegunCategoriaResponse findSubcategorias(@PathVariable Long id) {
        return service.findSubcategorias(id);
    }
    @GetMapping("/{id}/bienes")
    public BienesSegunCategoriaResponse findBienes(@PathVariable Long id) {
        return service.findBienes(id);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public CategoriaResponse update(@PathVariable Long id, @RequestBody CategoriaRequest request) {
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
