package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logisticas-service/rutas")
public class RutaController {
    private static final Logger LOGGER = LoggerFactory.getLogger(RutaController.class);

    private final RutaService rutaService;

    public RutaController(RutaService rutaService){
        this.rutaService = rutaService;
    }

    @GetMapping("")
    public List<RutaDTO> traerRutas(){
        return rutaService.traerRutas().stream().map(this::toDTO).toList();
    }

    @GetMapping("/{id}")
    public RutaDTO traerRuta(@PathVariable String id){
        return toDTO(rutaService.traerRuta(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarRuta(@PathVariable String id){
        rutaService.eliminarRuta(id);
    }

    // El chofer indica que arranca su ruta
    @PostMapping("/{id}/inicio")
    public void iniciarRuta(@PathVariable String id){
        rutaService.iniciarRuta(id);
    }

    // Planificación a demanda de todo lo pendiente
    @PostMapping("/planificar")
    public ResponseEntity<Void> planificarPendientes() {
        rutaService.planificarPendientes();
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    // URL de callback del planificador externo
    @PostMapping("/planificacion")
    public ResponseEntity<Void> recibirPlanificacion(@RequestBody PlanificacionRutaResponse response) {
        LOGGER.info("Callback de planificación {} ({})", response.planificacionID(), response.tipoEvento());
        rutaService.planificar(response);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    private RutaDTO toDTO(Ruta ruta){
        return new RutaDTO(ruta.getId(), ruta.getPatenteCamion(), ruta.getFecha(), ruta.getEstado(),
                ruta.getOrigen(), ruta.getParadas(), ruta.getPosicionActual(), ruta.getUltimaActualizacion());
    }
}
