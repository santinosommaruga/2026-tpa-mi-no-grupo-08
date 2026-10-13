package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de la Landing Page pública de DonaTrack (Frontend Server).
 * Carga dinámicamente las 4 métricas reales del sistema desde el backend (donaciones-service):
 * 1. Donaciones entregadas (Donaciones segmentadas con estado ENTREGADA)
 * 2. Entidades beneficiarias registradas
 * 3. Donantes activos registrados
 * 4. Donaciones registradas en el mes en curso
 * Si el backend está desconectado o no devuelve datos, muestra 0 por defecto (sin datos mockeados ficticios).
 */
@Controller
public class LandingController {

    private static final Logger log = LoggerFactory.getLogger(LandingController.class);

    private final WebApiCallerService webApiCallerService;

    public LandingController(WebApiCallerService webApiCallerService) {
        this.webApiCallerService = webApiCallerService;
    }

    @GetMapping({"/", "/index", "/index.html"})
    public String landing(Model model) {
        try {
            // 1. Donaciones segmentadas entregadas (estado = ENTREGADA)
            Long donacionesEntregadas = webApiCallerService.get("/metricas/donaciones-entregadas", Long.class);

            // 2. Entidades beneficiarias registradas
            Long entidadesBeneficiarias = webApiCallerService.get("/metricas/entidades-count", Long.class);

            // 3. Donantes activos registrados
            Long donantesActivos = webApiCallerService.get("/metricas/donantes-activos-count", Long.class);

            // 4. Donaciones registradas en el mes actual
            Long donacionesEsteMes = webApiCallerService.get("/metricas/donaciones-mes-actual", Long.class);

            model.addAttribute("donacionesEntregadasCount", donacionesEntregadas != null ? donacionesEntregadas : 0L);
            model.addAttribute("entidadesCount", entidadesBeneficiarias != null ? entidadesBeneficiarias : 0L);
            model.addAttribute("donantesActivosCount", donantesActivos != null ? donantesActivos : 0L);
            model.addAttribute("donacionesEsteMesCount", donacionesEsteMes != null ? donacionesEsteMes : 0L);

            log.info("Métricas cargadas exitosamente desde donaciones-service: entregadas={}, entidades={}, donantes={}, esteMes={}",
                    donacionesEntregadas, entidadesBeneficiarias, donantesActivos, donacionesEsteMes);

        } catch (Exception e) {
            log.warn("No se pudieron cargar métricas desde donaciones-service ({}), usando 0 por defecto: {}",
                    e.getClass().getSimpleName(), e.getMessage());
            // Si el backend no responde o hay error, mostrar 0 por defecto (nunca valores mockeados ficticios)
            model.addAttribute("donacionesEntregadasCount", 0L);
            model.addAttribute("entidadesCount", 0L);
            model.addAttribute("donantesActivosCount", 0L);
            model.addAttribute("donacionesEsteMesCount", 0L);
        }

        return "index"; // Renderiza src/main/resources/templates/index.html
    }
}
