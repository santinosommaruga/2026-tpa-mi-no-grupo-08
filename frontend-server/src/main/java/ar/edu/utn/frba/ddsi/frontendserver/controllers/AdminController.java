package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Vistas del panel de la persona administradora.
 * Cada vista usa layout/panel, que necesita en el Model: titulo, rol y paginaActiva.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    // Lo agrega a todas las vistas de este controller (arma la topbar y el sidebar)
    @ModelAttribute("rol")
    public String rol() {
        return "admin";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("titulo", "Dashboard · Administración");
        model.addAttribute("paginaActiva", "dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/registrar-donacion")
    public String registrarDonacion(Model model) {
        model.addAttribute("titulo", "Registro de Donantes y Donaciones");
        model.addAttribute("paginaActiva", "registrar-donacion");
        return "admin/registrar-donacion";
    }

    @GetMapping("/deposito")
    public String deposito(Model model) {
        model.addAttribute("titulo", "Donaciones en Depósito");
        model.addAttribute("paginaActiva", "deposito");
        return "admin/deposito";
    }

    @GetMapping("/asignacion")
    public String asignacion(Model model) {
        model.addAttribute("titulo", "Asignación de Donaciones");
        model.addAttribute("paginaActiva", "asignacion");
        return "admin/asignacion";
    }

    @GetMapping("/camiones")
    public String camiones(Model model) {
        model.addAttribute("titulo", "Administración de Entregas");
        model.addAttribute("paginaActiva", "camiones");
        return "admin/camiones";
    }

    @GetMapping("/ranking")
    public String ranking(Model model) {
        model.addAttribute("titulo", "Ranking de Donantes");
        model.addAttribute("paginaActiva", "ranking");
        return "admin/ranking";
    }

    @GetMapping("/importar-csv")
    public String importarCsv(Model model) {
        model.addAttribute("titulo", "Importar Donantes (CSV)");
        model.addAttribute("paginaActiva", "importar-csv");
        return "admin/importar-csv";
    }
}
