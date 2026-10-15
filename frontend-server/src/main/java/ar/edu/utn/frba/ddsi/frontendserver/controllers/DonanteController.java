package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Vistas del panel de la persona donante.
 * Cada vista usa layout/panel, que necesita en el Model: titulo, rol y paginaActiva.
 */
@Controller
@RequestMapping("/donante")
public class DonanteController {

    // Lo agrega a todas las vistas de este controller (arma la topbar y el sidebar)
    @ModelAttribute("rol")
    public String rol() {
        return "donante";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("titulo", "Dashboard · Donante");
        model.addAttribute("paginaActiva", "dashboard");
        return "donante/dashboard";
    }

    @GetMapping("/mis-donaciones")
    public String misDonaciones(Model model) {
        model.addAttribute("titulo", "Mis Donaciones");
        model.addAttribute("paginaActiva", "mis-donaciones");
        return "donante/mis-donaciones";
    }

    @GetMapping("/entidades")
    public String entidades(Model model) {
        model.addAttribute("titulo", "Entidades Beneficiarias");
        model.addAttribute("paginaActiva", "entidades");
        return "donante/entidades";
    }

    @GetMapping("/incentivos")
    public String incentivos(Model model) {
        model.addAttribute("titulo", "Incentivos");
        model.addAttribute("paginaActiva", "incentivos");
        return "donante/incentivos";
    }

    @GetMapping("/perfil")
    public String perfil(Model model) {
        model.addAttribute("titulo", "Mi Perfil");
        model.addAttribute("paginaActiva", "perfil");
        return "donante/perfil";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model) {
        model.addAttribute("titulo", "Notificaciones");
        model.addAttribute("paginaActiva", "notificaciones");
        return "donante/notificaciones";
    }

    @GetMapping("/seguimiento")
    public String seguimiento(Model model) {
        model.addAttribute("titulo", "Seguimiento de Entregas");
        model.addAttribute("paginaActiva", "seguimiento");
        return "donante/seguimiento";
    }
}
