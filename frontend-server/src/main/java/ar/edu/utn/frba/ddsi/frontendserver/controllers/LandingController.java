package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ar.edu.utn.frba.ddsi.frontendserver.services.EntregasPublicasService;

import java.util.List;

/**
 * Controlador de la Landing Page pública de DonaTrack (Frontend Server).
 * - Si el usuario ya está autenticado, lo redirige según su rol (ej: en el caso de ADMIN, a /admin/dashboard).
 * - Si es visitante anónimo, carga las métricas reales del sistema y las donaciones destacadas para el home.
 */
@Controller
public class LandingController {

    private static final Logger log = LoggerFactory.getLogger(LandingController.class);

    private final WebApiCallerService webApiCallerService;
    private final EntregasPublicasService entregasPublicasService;

    public LandingController(WebApiCallerService webApiCallerService, EntregasPublicasService entregasPublicasService) {
        this.webApiCallerService = webApiCallerService;
        this.entregasPublicasService = entregasPublicasService;
    }

    @GetMapping({"/", "/index"})
    public String landing(Model model, Authentication authentication, HttpSession session) {
        model.addAttribute("logueado", isUserAuthenticated(authentication, session));

        // 2. Cargar datos públicos de métricas y donaciones destacadas
        try {
            Long donacionesEntregadas = webApiCallerService.get("/metricas/donaciones-entregadas", Long.class);
            Long entidadesBeneficiarias = webApiCallerService.get("/metricas/entidades-count", Long.class);
            Long donantesActivos = webApiCallerService.get("/metricas/donantes-activos-count", Long.class);
            Long donacionesEsteMes = webApiCallerService.get("/metricas/donaciones-mes-actual", Long.class);
            List<DonacionDestacadaDTO> donacionesDestacadas = entregasPublicasService.destacadasConFotoDeEntrega();

            model.addAttribute("donacionesEntregadasCount", donacionesEntregadas != null ? donacionesEntregadas : 0L);
            model.addAttribute("entidadesCount", entidadesBeneficiarias != null ? entidadesBeneficiarias : 0L);
            model.addAttribute("donantesActivosCount", donantesActivos != null ? donantesActivos : 0L);
            model.addAttribute("donacionesEsteMesCount", donacionesEsteMes != null ? donacionesEsteMes : 0L);
            model.addAttribute("donacionesDestacadas", (donacionesDestacadas != null && !donacionesDestacadas.isEmpty()) ? donacionesDestacadas : List.of());

            log.info("Datos de landing cargados exitosamente: entregadas={}, entidades={}, donantes={}, esteMes={}, destacadas={}",
                    donacionesEntregadas, entidadesBeneficiarias, donantesActivos, donacionesEsteMes,
                    donacionesDestacadas != null ? donacionesDestacadas.size() : 0);

        } catch (Exception e) {
            log.warn("Error cargando métricas para la landing (usando valores por defecto 0): {}", e.getMessage());
            model.addAttribute("donacionesEntregadasCount", 0L);
            model.addAttribute("entidadesCount", 0L);
            model.addAttribute("donantesActivosCount", 0L);
            model.addAttribute("donacionesEsteMesCount", 0L);
            model.addAttribute("donacionesDestacadas", List.of());
        }

        return "index"; // Renderiza src/main/resources/templates/index.html
    }

    @GetMapping("/panel")
    public String panel(Authentication authentication, HttpSession session) {
        return getRedirectForLoggedInUser(authentication, session);
    }

    // Solo el bloque del carrusel (fragmento "destacadas" de index.html).
    // Lo pide app.js cada 60 s para actualizar las donaciones sin recargar la página.
    @GetMapping("/landing/donaciones-destacadas")
    public String donacionesDestacadas(Model model, Authentication authentication, HttpSession session) {
        model.addAttribute("logueado", isUserAuthenticated(authentication, session));
        List<DonacionDestacadaDTO> destacadas;
        try {
            destacadas = entregasPublicasService.destacadasConFotoDeEntrega();
        } catch (Exception e) {
            log.warn("No se pudieron actualizar las donaciones destacadas: {}", e.getMessage());
            destacadas = null;
        }
        model.addAttribute("donacionesDestacadas", destacadas != null ? destacadas : List.of());
        return "index :: destacadas";
    }

    private boolean isUserAuthenticated(Authentication authentication, HttpSession session) {
        if (authentication != null && authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken) &&
                !"anonymousUser".equals(authentication.getName())) {
            return true;
        }
        return session != null && session.getAttribute("username") != null;
    }

    private String getRedirectForLoggedInUser(Authentication authentication, HttpSession session) {
        boolean isAdmin = false;
        if (authentication != null) {
            isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
        }
        if (!isAdmin && session != null) {
            String rol = (String) session.getAttribute("rol");
            if ("ADMIN".equalsIgnoreCase(rol)) {
                isAdmin = true;
            }
        }
        if (isAdmin) {
            return "redirect:/admin/dashboard";
        }
        if (session != null) {
            String rol = (String) session.getAttribute("rol");
            if ("DONANTE".equalsIgnoreCase(rol)) return "redirect:/donante/dashboard";
            if ("ENTIDAD".equalsIgnoreCase(rol)) return "redirect:/entidad/dashboard";
            if ("REPARTIDOR".equalsIgnoreCase(rol)) return "redirect:/chofer/ruta";
        }
        return "redirect:/mapa-donaciones";
    }
}