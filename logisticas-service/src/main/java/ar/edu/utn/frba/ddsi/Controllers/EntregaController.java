package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.Services.impl.RutaServiceImpl;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logisticas-service/entregas")
public class EntregaController {
    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService){
        this.entregaService = entregaService;
    }

    @GetMapping("")
    public List<EntregaDTO> obtenerEntregas(){
        return entregaService.obtenerEntregas().stream().map(entrega -> toDTO(entrega)).toList();
    }

    @GetMapping("/{id}")
    public EntregaDTO obtenerEntrega(@PathVariable long id){
        return toDTO(entregaService.obtenerEntrega(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntregaDTO> modificarEntrega(@PathVariable long id, @RequestBody EntregaDTO entregaDTO){
        entregaService.modificarEntrega(id, entregaDTO);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(entregaDTO);
    }

    @PostMapping("/{id}/marcar-no-recibida")
    public void noRecibida(@PathVariable Long id) {
        entregaService.marcarNoRecibida(id);
    }
    @PostMapping("/{id}/no-recibida")
    public void noRecibida(@PathVariable long id, @RequestBody EntregaDTO entregaDTO){
        entregaService.noRecibida(id, entregaDTO);
    }
    @PostMapping("/{id}/inicio-traslado")
    public void inicioTraslado(@PathVariable long id, @RequestBody EntregaDTO entregaDTO){
        entregaService.iniciarTraslado(id, entregaDTO);
    }

    @PostMapping("/{id}/entrega-completada")
    public void completarEntrega(@PathVariable long id, @RequestBody EntregaDTO entregaDTO){
        entregaService.completarEntrega(id, entregaDTO);
    }



    @PostMapping("/{id}/vuelta-deposito")
    public void vueltaDeposito(@PathVariable long id, @RequestBody EntregaDTO entregaDTO){
        entregaService.vueltaDeposito(id, entregaDTO);
    }

    public EntregaDTO toDTO(Entrega entrega){
        return new EntregaDTO(entrega.getId(), entrega.getEstadoEntrega());
    }

}
