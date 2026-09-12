package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.ColeccionBienesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import lombok.AllArgsConstructor;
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
    public ColeccionBienesResponse findAll() {
        return service.findAll();
    }
    @GetMapping("/{idBien}")
    public BienResponse findByID(@PathVariable Long idBien) {
        return service.findByID(idBien);
    }
    @GetMapping("/tipos")
    public BienesSegunTipoBienResponse findByTipoBien(@RequestBody BienesSegunTipoBienRequest request) {
        return service.findByTipoBien(request);
    }

    /*
     * PUT
     * */

    @PutMapping("/{idBien}")
    public BienResponse update(@PathVariable Long idBien, @RequestBody BienRequest request) {
        return service.update(idBien, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idBien}")
    public void delete(@PathVariable Long idBien) {
        service.delete(idBien);
    }
}
