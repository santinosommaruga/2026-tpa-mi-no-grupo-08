package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionRequest;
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
    public DonacionSegmentadaResponse create(@RequestBody DonacionSegmentadaRequest request) {
        return service.create(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DonacionSegmentadaResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DonacionSegmentadaResponse findByID(@PathVariable Long id) {
        return service.findByID(id);
    }
    @PutMapping("/{id}")
    public DonacionSegmentadaResponse update(@PathVariable Long id, @RequestBody DonacionSegmentadaRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    @PutMapping("/{id}/actualizar-estado")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonacionSegmentadaResponse actualizarEstadoItemDonacion(@PathVariable Long id, @RequestBody CambioEstadoEntregaDonacionRequest request) {
        return service.updateEstadoItemDonacion(id, request);
    }
}
