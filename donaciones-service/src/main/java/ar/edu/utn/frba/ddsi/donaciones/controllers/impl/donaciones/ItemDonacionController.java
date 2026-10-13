package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ColeccionItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/items-donacion")
@AllArgsConstructor
public class ItemDonacionController {

    private final ItemDonacionService service;

    /*
     * POST
     */
    @PostMapping
    public ItemDonacionResponse create(@RequestBody ItemDonacionRequest request) {
        return service.create(request);
    }

    /*
     * GET
     */
    @GetMapping
    public ColeccionItemDonacionResponse findAll() {
        return service.findAll();
    }

    @GetMapping("/{idItem}")
    public ItemDonacionResponse findByID(@PathVariable Long idItem) {
        return service.findByID(idItem);
    }

    @GetMapping("/bien/{idBien}")
    public ColeccionItemDonacionResponse findByBien(@PathVariable Long idBien) {
        return service.findByBien(idBien);
    }

    /*
     * PUT
     */
    @PutMapping("/{idItem}")
    public ItemDonacionResponse update(@PathVariable Long idItem, @RequestBody ItemDonacionRequest request) {
        return service.update(idItem, request);
    }

    /*
     * DELETE
     */
    @DeleteMapping("/{idItem}")
    public void delete(@PathVariable Long idItem) {
        service.delete(idItem);
    }
}
