package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.create.CreateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.estado.UpdateEstadoItemDonacionRequest;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemDonacionResponse crearItemDonacion(@RequestBody CreateItemDonacionRequest request) {
        return itemDonacionService.crearItemDonacion(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<ItemDonacionResponse> findAll() {
        return itemDonacionService.findAll();
    }
    @GetMapping("/{idItemDonacion}")
    @ResponseStatus(HttpStatus.FOUND)
    public ItemDonacionResponse findByID(@PathVariable Long idItemDonacion) {
        return itemDonacionService.findByID(idItemDonacion);

    }
    @PutMapping("/{idItemDonacion}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionResponse actualizarItemDonacion(@PathVariable Long idItemDonacion, @RequestBody UpdateItemDonacionRequest request) {
        return itemDonacionService.actualizarItemDonacion(idItemDonacion, request);
    }
    @PutMapping("/{idItemDonacion}/actualizar-estado")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionResponse actualizarEstadoItemDonacion(@PathVariable Long idItemDonacion, @RequestBody UpdateEstadoItemDonacionRequest request) {
        return itemDonacionService.actualizarEstadoItemDonacion(idItemDonacion, request);
    }
    @DeleteMapping("/{idItemDonacion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItemDonacion(@PathVariable Long idItemDonacion) {
        itemDonacionService.deleteByID(idItemDonacion);
    }
}
