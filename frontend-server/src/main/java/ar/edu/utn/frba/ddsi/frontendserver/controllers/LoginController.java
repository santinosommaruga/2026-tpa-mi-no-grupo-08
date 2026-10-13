package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de Inicio de Sesión de DonaTrack (Frontend Server).
 * Carga dinámicamente las 4 métricas reales del sistema (al igual que la landing):
 * 1. Donaciones entregadas (Donaciones segmentadas con estado ENTREGADA)
 * 2. Entidades beneficiarias registradas
 * 3. Donantes activos registrados
 * 4. Donaciones registradas en el mes en curso
 */
@Controller
public class LoginController {

    private final WebApiCallerService webApiCallerService;

    public LoginController(WebApiCallerService webApiCallerService) {
        this.webApiCallerService = webApiCallerService;
    }

    @GetMapping("/login")
    public String login(Model model) {
        try {
            // 1. Donaciones segmentadas entregadas (estado = ENTREGADA)
            Long donacionesEntregadas = webApiCallerService.get("/metricas/donaciones-entregadas", Long.class);

            // 2. Entidades beneficiarias registradas
            Long entidadesBeneficiarias = webApiCallerService.get("/metricas/entidades-count", Long.class);

            // 3. Donantes activos
            Long donantesActivos = webApiCallerService.get("/metricas/donantes-activos-count", Long.class);

            // 4. Donaciones registradas en el mes actual
            Long donacionesEsteMes = webApiCallerService.get("/metricas/donaciones-mes-actual", Long.class);

            model.addAttribute("donacionesEntregadasCount", donacionesEntregadas != null ? donacionesEntregadas : 0L);
            model.addAttribute("entidadesCount", entidadesBeneficiarias != null ? entidadesBeneficiarias : 0L);
            model.addAttribute("donantesActivosCount", donantesActivos != null ? donantesActivos : 0L);
            model.addAttribute("donacionesEsteMesCount", donacionesEsteMes != null ? donacionesEsteMes : 0L);

        } catch (Exception e) {
            // Valores de reserva en caso de desconexión del backend (0L)
            model.addAttribute("donacionesEntregadasCount", 0L);
            model.addAttribute("entidadesCount", 0L);
            model.addAttribute("donantesActivosCount", 0L);
            model.addAttribute("donacionesEsteMesCount", 0L);
        }

        return "login"; // Renderiza src/main/resources/templates/login.html
    }
}
