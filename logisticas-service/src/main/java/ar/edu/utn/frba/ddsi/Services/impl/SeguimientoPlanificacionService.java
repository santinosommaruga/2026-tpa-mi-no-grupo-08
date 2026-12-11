package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.EstadoPlanificacionResponse;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.Repositories.spring.SolicitudPlanificacionRepositorySpringData;
import ar.edu.utn.frba.ddsi.Services.PlanificacionExternaService;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.models.entities.Planificacion.SolicitudPlanificacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

// El resultado de una planificación llega por dos vías y las dos terminan acá:
//  - callback (webhook) del planificador, cuando la app tiene una URL pública registrada
//  - polling: cada 30 s se consultan los pedidos pendientes con GET /plan-route/{id}
// Registrar la misma ruta dos veces no pasa nada: RutaServiceImpl ignora las rutas ya registradas.
@Service
public class SeguimientoPlanificacionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SeguimientoPlanificacionService.class);
    private static final Duration ESPERA_MAXIMA = Duration.ofHours(24);

    private final PlanificacionExternaService planificacionExterna;
    private final RutaService rutaService;
    private final SolicitudPlanificacionRepositorySpringData solicitudes;
    private final boolean pollingHabilitado;

    public SeguimientoPlanificacionService(PlanificacionExternaService planificacionExterna,
                                           RutaService rutaService,
                                           SolicitudPlanificacionRepositorySpringData solicitudes,
                                           @Value("${planificacion_polling_habilitado:true}") boolean pollingHabilitado) {
        this.planificacionExterna = planificacionExterna;
        this.rutaService = rutaService;
        this.solicitudes = solicitudes;
        this.pollingHabilitado = pollingHabilitado;
    }

    public void procesar(PlanificacionRutaResponse respuesta, String via) {
        String id = respuesta.planificacionID();
        if (respuesta.fallo()) {
            String motivo = motivo(respuesta.error());
            LOGGER.warn("La planificación {} falló ({}): {}", id, via, motivo);
            marcar(id, SolicitudPlanificacion.FALLIDA, motivo);
            return;
        }
        rutaService.planificar(respuesta);
        marcar(id, SolicitudPlanificacion.COMPLETADA, null);
        LOGGER.info("Planificación {} registrada ({}): {} rutas", id, via,
                respuesta.data() == null || respuesta.data().rutas() == null ? 0 : respuesta.data().rutas().size());
    }

    public int enCurso() {
        return solicitudes.findByEstado(SolicitudPlanificacion.PENDIENTE).size();
    }

    @Scheduled(initialDelayString = "${planificacion_polling_inicio_ms:60000}",
            fixedDelayString = "${planificacion_polling_ms:30000}")
    public void consultarPendientes() {
        if (!pollingHabilitado) return;
        for (SolicitudPlanificacion solicitud : solicitudes.findByEstado(SolicitudPlanificacion.PENDIENTE)) {
            try {
                consultar(solicitud);
            } catch (Exception e) {
                LOGGER.warn("No se pudo consultar la planificación {}: {}", solicitud.getId(), e.getMessage());
            }
        }
    }

    private void consultar(SolicitudPlanificacion solicitud) {
        if (solicitud.getFechaPedido() != null
                && solicitud.getFechaPedido().plus(ESPERA_MAXIMA).isBefore(Instant.now())) {
            marcar(solicitud.getId(), SolicitudPlanificacion.FALLIDA, "Sin resultado después de 24 horas");
            return;
        }
        EstadoPlanificacionResponse estado = planificacionExterna.consultarEstado(solicitud.getId());
        if (estado == null || estado.estado() == null) return;
        switch (estado.estado()) {
            case "COMPLETED" -> procesar(new PlanificacionRutaResponse(solicitud.getId(), null, "routing.completed",
                    Instant.now().toString(), estado.resultado(), null), "polling");
            case "FAILED" -> procesar(new PlanificacionRutaResponse(solicitud.getId(), null, "routing.failed",
                    Instant.now().toString(), null, estado.error() == null ? Map.of() : estado.error()), "polling");
            default -> LOGGER.debug("Planificación {} todavía {}", solicitud.getId(), estado.estado());
        }
    }

    private void marcar(String id, String estado, String detalle) {
        if (id == null) return;
        solicitudes.findById(id).ifPresent(solicitud -> {
            solicitud.resolver(estado, detalle);
            solicitudes.save(solicitud);
        });
    }

    private String motivo(Map<String, Object> error) {
        if (error == null || error.isEmpty()) return "sin detalle";
        Object mensaje = error.get("message");
        Object codigo = error.get("code");
        return (codigo != null ? codigo + ": " : "") + (mensaje != null ? mensaje : error.toString());
    }
}
