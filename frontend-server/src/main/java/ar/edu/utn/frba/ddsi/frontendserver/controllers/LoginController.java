package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de Inicio de Sesión de DonaTrack (Frontend Server).
 * - Si el usuario ya está autenticado, intentar acceder al login lo redirige automáticamente a su dashboard (ej: admin a /admin/dashboard).
 * - Si no está autenticado, carga dinámicamente las 4 métricas para el panel lateral de bienvenida de login.html.
 */
@Controller
public class LoginController {

    private final WebApiCallerService webApiCallerService;

    public LoginController(WebApiCallerService webApiCallerService) {
        this.webApiCallerService = webApiCallerService;
    }

    @GetMapping("/login")
    public String login(Model model, Authentication authentication, HttpSession session) {
        // Si el usuario ya está logueado, redirigir según su rol (en el caso de admin, al dashboard)
        if (isUserAuthenticated(authentication, session)) {
            return getRedirectForLoggedInUser(authentication, session);
        }

        try {
            // Cargar métricas para el panel de bienvenida
            Long donacionesEntregadas = webApiCallerService.get("/metricas/donaciones-entregadas", Long.class);
            Long entidadesBeneficiarias = webApiCallerService.get("/metricas/entidades-count", Long.class);
            Long donantesActivos = webApiCallerService.get("/metricas/donantes-activos-count", Long.class);
            Long donacionesEsteMes = webApiCallerService.get("/metricas/donaciones-mes-actual", Long.class);

            model.addAttribute("donacionesEntregadasCount", donacionesEntregadas != null ? donacionesEntregadas : 0L);
            model.addAttribute("entidadesCount", entidadesBeneficiarias != null ? entidadesBeneficiarias : 0L);
            model.addAttribute("donantesActivosCount", donantesActivos != null ? donantesActivos : 0L);
            model.addAttribute("donacionesEsteMesCount", donacionesEsteMes != null ? donacionesEsteMes : 0L);

        } catch (Exception e) {
            model.addAttribute("donacionesEntregadasCount", 0L);
            model.addAttribute("entidadesCount", 0L);
            model.addAttribute("donantesActivosCount", 0L);
            model.addAttribute("donacionesEsteMesCount", 0L);
        }

        return "login"; // Renderiza src/main/resources/templates/login.html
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
        return "redirect:/mapa-donaciones.html";
    }
}