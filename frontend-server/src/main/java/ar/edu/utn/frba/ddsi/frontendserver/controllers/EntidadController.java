package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Vistas del panel de la entidad beneficiaria.
 * Cada vista usa layout/panel, que necesita en el Model: titulo, rol y paginaActiva.
 */
@Controller
@RequestMapping("/entidad")
public class EntidadController {

    // Lo agrega a todas las vistas de este controller (arma la topbar y el sidebar)
    @ModelAttribute("rol")
    public String rol() {
        return "entidad";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("titulo", "Dashboard · Entidad Beneficiaria");
        model.addAttribute("paginaActiva", "dashboard");
        return "entidad/dashboard";
    }

    @GetMapping("/necesidades")
    public String necesidades(Model model) {
        model.addAttribute("titulo", "Registro de Necesidades");
        model.addAttribute("paginaActiva", "necesidades");
        return "entidad/necesidades";
    }

    @GetMapping("/donaciones-asignadas")
    public String donacionesAsignadas(Model model) {
        model.addAttribute("titulo", "Donaciones Asignadas");
        model.addAttribute("paginaActiva", "donaciones-asignadas");
        return "entidad/donaciones-asignadas";
    }

    @GetMapping("/confirmar-recepcion")
    public String confirmarRecepcion(Model model) {
        model.addAttribute("titulo", "Confirmación de Recepción");
        model.addAttribute("paginaActiva", "confirmar-recepcion");
        return "entidad/confirmar-recepcion";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model) {
        model.addAttribute("titulo", "Notificaciones");
        model.addAttribute("paginaActiva", "notificaciones");
        return "entidad/notificaciones";
    }

    @GetMapping("/seguimiento")
    public String seguimiento(Model model) {
        model.addAttribute("titulo", "Seguimiento de Entregas");
        model.addAttribute("paginaActiva", "seguimiento");
        return "entidad/seguimiento";
    }
}
