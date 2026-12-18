package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.ConfirmacionEntregaRequest;
import ar.edu.utn.frba.ddsi.DTOs.CrearEntregaRequest;
import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.DTOs.NoRecibidaRequest;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ar.edu.utn.frba.ddsi.DTOs.EntregaPublicaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;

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
        return entregaService.obtenerEntregas().stream().map(this::toDTO).toList();
    }

    // Entregas ya concretadas, para el mapa público de la landing (sin datos del donante)
    @GetMapping("/publicas")
    public List<EntregaPublicaDTO> entregasPublicas(){
        return entregaService.obtenerEntregas().stream()
            .filter(e -> e.getEstadoEntrega() == EstadoEntrega.ENTREGADA)
            .filter(e -> e.getDonacion() != null && e.getDonacion().getId() != null && e.getEntidadBeneficiaria() != null)
            .map(e -> new EntregaPublicaDTO(
                e.getDonacion().getId(),
                e.getFechaEntrega(),
                e.getEntidadBeneficiaria().getDireccion(),
                e.getEntidadBeneficiaria().getLatitud(),
                e.getEntidadBeneficiaria().getLongitud(),
                e.getFotos()))
            .toList();
    }

    @GetMapping("/{id}")
    public EntregaDTO obtenerEntrega(@PathVariable String id){
        return toDTO(entregaService.obtenerEntrega(id));
    }

    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    public EntregaDTO crearEntrega(@RequestBody CrearEntregaRequest request){
        return toDTO(entregaService.crearEntrega(request));
    }

    @PutMapping("/{id}")
    public EntregaDTO modificarEntrega(@PathVariable String id, @RequestBody CrearEntregaRequest request){
        return toDTO(entregaService.modificarEntrega(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarEntrega(@PathVariable String id){
        entregaService.eliminarEntrega(id);
    }

    @PostMapping("/{id}/entrega-completada")
    public void completarEntrega(@PathVariable String id, @RequestBody(required = false) ConfirmacionEntregaRequest request){
        entregaService.confirmarEntrega(id, request == null ? List.of() : request.fotos());
    }

    @PostMapping("/{id}/fotos")
    public void agregarFotos(@PathVariable String id, @RequestBody ConfirmacionEntregaRequest request){
        entregaService.agregarFotos(id, request.fotos());
    }

    @PostMapping("/{id}/no-recibida")
    public void noRecibida(@PathVariable String id, @RequestBody NoRecibidaRequest request){
        entregaService.marcarNoRecibida(id, request.motivo());
    }

    @PostMapping("/{id}/vuelta-deposito")
    public void vueltaDeposito(@PathVariable String id){
        entregaService.vueltaDeposito(id);
    }

    private EntregaDTO toDTO(Entrega entrega){
        return new EntregaDTO(
                entrega.getId(),
                entrega.getCodigo(),
                entrega.getEstadoEntrega(),
                entrega.getRutaId(),
                entrega.getPatenteCamion(),
                entrega.getDonacion() == null ? null : entrega.getDonacion().getId(),
                // Para que el front le muestre a cada donante solo sus entregas
                entrega.getDonacion() == null || entrega.getDonacion().getDonante() == null ? null : entrega.getDonacion().getDonante().getId(),
                entrega.getEntidadBeneficiaria() == null ? null : entrega.getEntidadBeneficiaria().getId(),
                entrega.getFechaEntrega(),
                entrega.getFotos(),
                entrega.getMotivoNoEntrega(),
                entrega.getFechaNoEntrega(),
                entrega.getNoEntregaReportadaPor());
    }
}
