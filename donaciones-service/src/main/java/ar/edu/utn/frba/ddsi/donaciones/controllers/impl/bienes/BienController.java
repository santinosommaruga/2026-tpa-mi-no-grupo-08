package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bienes")
@AllArgsConstructor
public class BienController{
    protected BienService service;

    /*
     * POST
     * */

    @PostMapping
    public BienResponse create(@RequestBody BienRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public List<BienResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public BienResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @GetMapping("/tipos")
    public BienesSegunTipoBienResponse findByTipoBien(@RequestBody BienesSegunTipoBienRequest request) {
        return service.findByTipoBien(request);
    }

    /*
     * PUT
     * */

    @PutMapping("/{id}")
    public BienResponse update(@PathVariable Long id, @RequestBody BienRequest request) {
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
