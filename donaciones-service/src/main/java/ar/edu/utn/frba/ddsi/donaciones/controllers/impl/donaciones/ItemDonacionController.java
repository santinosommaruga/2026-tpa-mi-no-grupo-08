package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.EstadoItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/items-donados")
@AllArgsConstructor
public class ItemDonacionController{
    protected ItemDonacionService service;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemDonacionResponse create(@RequestBody ItemDonacionRequest request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ItemDonacionResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ItemDonacionResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public ItemDonacionResponse update(@PathVariable Long id, @RequestBody ItemDonacionRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    @PutMapping("/{id}/actualizar-estado")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionResponse actualizarEstadoItemDonacion(@PathVariable Long id, @RequestBody EstadoItemDonacionRequest request) {
        return service.updateEstadoItemDonacion(id, request);
    }
}
