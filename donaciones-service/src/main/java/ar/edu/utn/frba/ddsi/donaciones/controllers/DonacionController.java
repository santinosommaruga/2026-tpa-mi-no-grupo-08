package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.disable.DisableDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update.UpdateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones")
@AllArgsConstructor
public class DonacionController {

    private final DonacionService donacionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonacionResponse crearDonacion(@RequestBody CreateDonacionRequest request) {
        return donacionService.crearDonacion(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<DonacionResponse> findAll() {
        return donacionService.findAll();
    }
    @GetMapping("/{idDonacion}")
    @ResponseStatus(HttpStatus.FOUND)
    public DonacionResponse findByID(@PathVariable Long idDonacion) {
        return donacionService.findByID(idDonacion);
    }
    @PutMapping("/{idDonacion}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonacionResponse actualizarDonacion(@PathVariable Long idDonacion, @RequestBody UpdateDonacionRequest request) {
        return donacionService.actualizarDonacion(idDonacion, request);
    }
    @DeleteMapping("/{idDonacion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarDonacion(@PathVariable Long idDonacion) {
        donacionService.deleteByID(idDonacion);
    }
}
