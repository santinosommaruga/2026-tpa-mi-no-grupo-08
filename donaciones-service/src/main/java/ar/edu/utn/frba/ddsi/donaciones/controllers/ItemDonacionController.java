package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.disable.DisableItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.ItemDonacionEnProcesoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.create.CreateItemDonacionEnProcesoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.disable.DisableItemDonacionEnProcesoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.update.UpdateEstadoItemDonacionEnProcesoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.update.UpdateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/items-donados")
@AllArgsConstructor
public class ItemDonacionController {
    private final ItemDonacionService itemDonacionService;

    @PostMapping("/{idsItemDonacion}/crear-proceso")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemDonacionResponse crearItemDonacionEnProceso(@PathVariable Long idItemDonacion, @RequestParam(defaultValue = "1") int cantidadUnidades, @RequestBody CreateItemDonacionEnProcesoRequest request) {
        return null;
    }
    @PutMapping("/{idsItemDonacion}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionResponse actualizarItemDonacion(@PathVariable Long idItemDonacion, @RequestBody UpdateItemDonacionRequest request) {
        return null;
    }
    @PostMapping("/{idsItemDonacion}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionResponse desactivarItemDonacion(@PathVariable Long idItemDonacion, @RequestBody DisableItemDonacionRequest request) {
        return null;
    }
    @DeleteMapping("/{idsItemDonacion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarItemDonacion(@PathVariable Long idItemDonacion) {
    }
    @GetMapping("/{idsItemDonacion}/itemsEnProceso")
    @ResponseStatus(HttpStatus.FOUND)
    public List<ItemDonacionEnProcesoResponse> obtenerItemsDonacionesEnProceso(@PathVariable Long idItemDonacion) {
        return null;
    }
    @GetMapping("/{idsItemDonacion}/{idItemDonacionEnProceso}")
    @ResponseStatus(HttpStatus.FOUND)
    public ItemDonacionEnProcesoResponse obtenerItemDonacionEnProceso(@PathVariable Long idItemDonacion, @PathVariable Long idDonacionEnProceso) {
        return null;
    }
    @PutMapping("/{idsItemDonacion}/{idItemDonacionEnProceso}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionEnProcesoResponse actualizarEstadoItemDonacionEnProceso(@PathVariable Long idItemDonacionEnProceso, @RequestBody UpdateEstadoItemDonacionEnProcesoRequest request) {
        return null;
    }
    @PostMapping("/{idsItemDonacion}/{idItemDonacionEnProceso}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionEnProcesoResponse desactivarItemDonacionEnProceso(@PathVariable Long id, @RequestBody DisableItemDonacionEnProcesoRequest request) {
        return null;
    }
    @DeleteMapping("/{idsItemDonacion}/{idItemDonacionEnProceso}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarItemDonacionEnProceso(@PathVariable Long idItemDonacion, @PathVariable Long itemDonacionEnProceso) {
    }
}
