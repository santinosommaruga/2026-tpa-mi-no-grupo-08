package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.CreateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.UpdateBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.BienService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bienes")
@AllArgsConstructor
public class BienController {
    private final BienService bienService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BienResponse crearBien(@RequestBody CreateBienRequest request) {
        return bienService.crearBien(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<BienResponse> findAll() {
        return bienService.findAll();
    }
    @GetMapping("/{idBien}")
    @ResponseStatus(HttpStatus.FOUND)
    public BienResponse findByID(@PathVariable Long idBien) {
        return bienService.findByID(idBien);

    }
    @PutMapping("/{idBien}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public BienResponse actualizarBien(@PathVariable Long idBien, @RequestBody UpdateBienRequest request) {
        return bienService.actualizarBien(idBien, request);
    }
    @DeleteMapping("/{idBien}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBien(@PathVariable Long idBien) {
        bienService.deleteByID(idBien);
    }
}
