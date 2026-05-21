package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.disable.DisableDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.disable.DisableDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.disable.DisableItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.disable.DisableItemDonacionEnProcesoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.disable.DisableItemDonacionEnProcesoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.update.UpdateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.update.UpdateItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update.UpdateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update.UpdateDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.GetDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.create.CreateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.create.CreateItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.GetItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.create.CreateItemDonacionEnProcesoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.create.CreateItemDonacionEnProcesoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.update.UpdateEstadoItemDonacionEnProcesoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.itemDonacionEnProceso.update.UpdateEstadoItemDonacionEnProcesoResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionesService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones")
public class DonacionesController {

    private final DonacionesService donacionesService;

    public DonacionesController(DonacionesService donacionesService) {
        this.donacionesService = donacionesService;
    }

    @PostMapping("/crear")
    public CreateDonacionResponse crearDonacion(@RequestBody CreateDonacionRequest request) {
        return null;
    }
    @GetMapping
    public List<GetDonacionResponse> obtenerTodasLasDonaciones() {
        return null;
    }
    @GetMapping("/{idDonacion}")
    public GetDonacionResponse obtenerDonacion(@PathVariable Long idDonacion) {
        return null;
    }
    @PostMapping("/{idDonacion}")
    public UpdateDonacionResponse actualizarDonacion(@PathVariable Long idDonacion, @RequestBody UpdateDonacionRequest request) {
        return null;
    }
    @PostMapping("/{idDonacion}/desactivar")
    public DisableDonacionResponse desactivarDonacion(@PathVariable Long idDonacion, @RequestBody DisableDonacionRequest request) {
        return null;
    }


    @PostMapping("/{idDonacion}/crearItem")
    public CreateItemDonacionResponse crearItemDonacion(@RequestBody CreateItemDonacionRequest request) {
        return null;
    }
    @GetMapping("/{idDonacion}/items")
    public List<GetItemDonacionResponse> obtenerItemsDonacion(@PathVariable Long idDonacion) {
        return null;
    }
    @GetMapping("/{idDonacion}/{idItemDonacion}")
    public GetItemDonacionResponse obtenerItemDonacion(@PathVariable Long idDonacion, @PathVariable Long idItemDonacion) {
        return null;
    }
    @PostMapping("/{idDonacion}/{idItemDonacion}")
    public UpdateItemDonacionResponse actualizarItemDonacion(@PathVariable Long idDonacion, @PathVariable Long idItemDonacion, @RequestBody UpdateItemDonacionRequest request) {
        return null;
    }
    @PostMapping("/items/{idItemDonacion}/desactivar")
    public DisableItemDonacionRequest desactivarItemDonacion(@PathVariable Long idItemDonacion, @RequestBody DisableItemDonacionRequest request) {
        return null;
    }

    @PostMapping("{idDonacion}/{idItemDonacion}/crearDonacionEnProceso")
    public CreateItemDonacionEnProcesoResponse crearItemDonacionEnProceso(@RequestBody CreateItemDonacionEnProcesoRequest request) {
        return null;
    }
    @GetMapping("/{idDonacion}/{idItemDonacion}/itemsEnProceso")
    public List<GetItemDonacionEnProcesoResponse> obtenerItemsDonacionesEnProceso(@PathVariable Long idDonacion, @PathVariable Long idItemDonacion) {
        return null;
    }
    @GetMapping("/{idDonacion}/{idItemDonacion}/{idItemDonacionEnProceso}")
    public GetItemDonacionEnProcesoResponse obtenerItemDonacionEnProceso(@PathVariable Long idDonacion, @PathVariable Long idItemDonacion, @PathVariable Long idDonacionEnProceso) {
        return null;
    }
    @PostMapping("/{idItemDonacionEnProceso}/actualizarEstado")
    public UpdateEstadoItemDonacionEnProcesoResponse actualizarEstadoItemDonacionEnProceso(@PathVariable Long idItemDonacionEnProceso, @RequestBody UpdateEstadoItemDonacionEnProcesoRequest request) {
        return null;
    }
    @PostMapping("/itemsEnProceso/{idItemDonacionEnProceso}/desactivar")
    public DisableItemDonacionEnProcesoResponse desactivarItemDonacionEnProceso(@PathVariable Long id, @RequestBody DisableItemDonacionEnProcesoRequest request) {
        return null;
    }

}
