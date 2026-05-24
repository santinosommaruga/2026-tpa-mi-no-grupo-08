package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.disable.DisableDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update.UpdateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.*;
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

    @PostMapping("/crear")
    @ResponseStatus(HttpStatus.CREATED)
    public DonacionResponse crearDonacion(@RequestBody CreateDonacionRequest request) {
        return donacionService.create(request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<DonacionResponse> obtenerTodasLasDonaciones() {
        return donacionService.findAll();
    }
    @GetMapping("/{idDonacion}")
    @ResponseStatus(HttpStatus.FOUND)
    public DonacionResponse obtenerDonacion(@PathVariable Long idDonacion) {
        return null;
    }
    @GetMapping("/{idDonacion}/items")
    @ResponseStatus(HttpStatus.FOUND)
    public List<ItemDonacionResponse> obtenerItemsDonacion(@PathVariable Long idDonacion) {
        return null;
    }
    @GetMapping("/{idDonacion}/{idsItemDonacion}")
    @ResponseStatus(HttpStatus.FOUND)
    public ItemDonacionResponse obtenerItemDonacion(@PathVariable Long idDonacion, @PathVariable Long idItemDonacion) {
        return null;
    }
    @GetMapping("/{idDonacion}/{idsItemDonacion}/itemsEnProceso")
    @ResponseStatus(HttpStatus.FOUND)
    public List<ItemDonacionEnProcesoResponse> obtenerItemsDonacionesEnProceso(@PathVariable Long idDonacion, @PathVariable Long idItemDonacion) {
        return null;
    }
    @GetMapping("/{idDonacion}/{idsItemDonacion}/{idItemDonacionEnProceso}")
    @ResponseStatus(HttpStatus.FOUND)
    public ItemDonacionEnProcesoResponse obtenerItemDonacionEnProceso(@PathVariable Long idDonacion, @PathVariable Long idItemDonacion, @PathVariable Long idDonacionEnProceso) {
        return null;
    }
    @PutMapping("/{idDonacion}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonacionResponse actualizarDonacion(@PathVariable Long idDonacion, @RequestBody UpdateDonacionRequest request) {
        return null;
    }

    @PostMapping("/{idDonacion}/desactivar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonacionResponse desactivarDonacion(@PathVariable Long idDonacion, @RequestBody DisableDonacionRequest request) {
        return null;
    }

    @DeleteMapping("/{idDonacion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarDonacion(@PathVariable Long idDonacion) {
    }
}
