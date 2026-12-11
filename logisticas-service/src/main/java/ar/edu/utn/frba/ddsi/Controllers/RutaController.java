package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.Services.impl.FirmaWebhookPlanificacion;
import ar.edu.utn.frba.ddsi.Services.impl.SeguimientoPlanificacionService;
import tools.jackson.databind.json.JsonMapper;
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
    private final SeguimientoPlanificacionService seguimientoPlanificacion;
    private final FirmaWebhookPlanificacion firmaWebhook;
    private final JsonMapper jsonMapper;

    public RutaController(RutaService rutaService, SeguimientoPlanificacionService seguimientoPlanificacion,
                          FirmaWebhookPlanificacion firmaWebhook, JsonMapper jsonMapper){
        this.rutaService = rutaService;
        this.seguimientoPlanificacion = seguimientoPlanificacion;
        this.firmaWebhook = firmaWebhook;
        this.jsonMapper = jsonMapper;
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
    public ResponseEntity<java.util.Map<String, Integer>> planificarPendientes() {
        int entregas = rutaService.planificarPendientesAhora();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(java.util.Map.of("entregas", entregas));
    }

    // Pedidos al planificador que todavía no tienen resultado (el front muestra "calculando rutas")
    @GetMapping("/planificaciones/en-curso")
    public java.util.Map<String, Integer> planificacionesEnCurso() {
        return java.util.Map.of("cantidad", seguimientoPlanificacion.enCurso());
    }

    // URL de callback (webhook) del planificador externo.
    // Se recibe el cuerpo crudo para verificar la firma X-Signature antes de interpretarlo.
    // El planificador espera un 200 en menos de 5 segundos.
    @PostMapping("/planificacion")
    public ResponseEntity<Void> recibirPlanificacion(@RequestBody byte[] cuerpo,
                                                     @RequestHeader(value = "X-Signature", required = false) String firma) {
        if (!firmaWebhook.esValida(cuerpo, firma)) {
            LOGGER.warn("Callback de planificación rechazado: firma X-Signature inválida o ausente");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        PlanificacionRutaResponse response = jsonMapper.readValue(cuerpo, PlanificacionRutaResponse.class);
        LOGGER.info("Callback de planificación {} ({})", response.planificacionID(), response.tipoEvento());
        seguimientoPlanificacion.procesar(response, "callback");
        return ResponseEntity.ok().build();
    }

    private RutaDTO toDTO(Ruta ruta){
        return new RutaDTO(ruta.getId(), ruta.getPatenteCamion(), ruta.getFecha(), ruta.getEstado(),
                ruta.getOrigen(), ruta.getParadas(), ruta.getPosicionActual(), ruta.getUltimaActualizacion());
    }
}
