package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Controlador de la Landing Page pública de DonaTrack (Frontend Server).
 * Carga dinámicamente:
 * 1. Las 4 métricas reales de impacto desde el backend (donaciones-service).
 * 2. Las 10 donaciones destacadas del último mes entregadas para el carrusel.
 * Si el backend está desconectado o no devuelve datos, envía 0 a las métricas y lista vacía a las destacadas (para renderizar el Empty State).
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

            // 5. Donaciones destacadas del último mes para el carrusel
            List<DonacionDestacadaDTO> donacionesDestacadas = webApiCallerService.getList("/metricas/donaciones-destacadas", DonacionDestacadaDTO.class);

            model.addAttribute("donacionesEntregadasCount", donacionesEntregadas != null ? donacionesEntregadas : 0L);
            model.addAttribute("entidadesCount", entidadesBeneficiarias != null ? entidadesBeneficiarias : 0L);
            model.addAttribute("donantesActivosCount", donantesActivos != null ? donantesActivos : 0L);
            model.addAttribute("donacionesEsteMesCount", donacionesEsteMes != null ? donacionesEsteMes : 0L);
            model.addAttribute("donacionesDestacadas", (donacionesDestacadas != null && !donacionesDestacadas.isEmpty()) ? donacionesDestacadas : List.of());

            log.info("Datos de landing cargados exitosamente: entregadas={}, entidades={}, donantes={}, esteMes={}, destacadas={}",
                    donacionesEntregadas, entidadesBeneficiarias, donantesActivos, donacionesEsteMes,
                    donacionesDestacadas != null ? donacionesDestacadas.size() : 0);

        } catch (Exception e) {
            log.warn("No se pudieron cargar datos desde donaciones-service ({}), usando valores por defecto: {}",
                    e.getClass().getSimpleName(), e.getMessage());
            // Si el backend no responde o hay error, mostrar 0 y lista vacía (Empty State)
            model.addAttribute("donacionesEntregadasCount", 0L);
            model.addAttribute("entidadesCount", 0L);
            model.addAttribute("donantesActivosCount", 0L);
            model.addAttribute("donacionesEsteMesCount", 0L);
            model.addAttribute("donacionesDestacadas", List.of());
        }

        return "index"; // Renderiza src/main/resources/templates/index.html
    }
}
