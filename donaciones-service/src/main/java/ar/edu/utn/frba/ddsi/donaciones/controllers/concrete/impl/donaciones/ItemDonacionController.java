package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.EstadoItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/items-donados")
@AllArgsConstructor
public class ItemDonacionController extends GenericCRUDControllerImpl<ItemDonacionService, ItemDonacionRequest, ItemDonacionResponse> {
    @PutMapping("/{id}/actualizar-estado")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ItemDonacionResponse actualizarEstadoItemDonacion(@PathVariable Long id, @RequestBody EstadoItemDonacionRequest request) {
        return service.updateEstadoItemDonacion(id, request);
    }
}
