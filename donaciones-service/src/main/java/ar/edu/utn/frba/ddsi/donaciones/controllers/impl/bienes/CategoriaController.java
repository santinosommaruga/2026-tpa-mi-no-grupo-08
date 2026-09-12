package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienesSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.ColeccionCategoriasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.data.SubcategoriasSegunCategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.CategoriaService;
import lombok.AllArgsConstructor;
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
    public ColeccionCategoriasResponse findAll() {
        return service.findAll();
    }
    @GetMapping("/{idCategoria}")
    public CategoriaResponse findByID(@PathVariable Long idCategoria) {
        return service.findByID(idCategoria);
    }

    @GetMapping("/{idCategoria}/subcategorias")
    public SubcategoriasSegunCategoriaResponse findSubcategorias(@PathVariable Long idCategoria) {
        return service.findSubcategorias(idCategoria);
    }
    @GetMapping("/{idCategoria}/bienes")
    public BienesSegunCategoriaResponse findBienes(@PathVariable Long idCategoria) {
        return service.findBienes(idCategoria);
    }

    /*
     * PUT
     * */

    @PutMapping("/{idCategoria}")
    public CategoriaResponse update(@PathVariable Long idCategoria, @RequestBody CategoriaRequest request) {
        return service.update(idCategoria, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idCategoria}")
    public void delete(@PathVariable Long idCategoria) {
        service.delete(idCategoria);
    }
}
