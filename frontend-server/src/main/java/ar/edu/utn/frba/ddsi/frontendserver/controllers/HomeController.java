package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /**
     * Mapeo para el registro público de usuarios y organizaciones
     * Soporta rutas directas y la petición a /templates/registro.html
     */
    @GetMapping({"/registro", "/registro.html", "/templates/registro.html"})
    public String registro() {
        return "registro"; // Renderiza src/main/resources/templates/registro.html
    }

    @GetMapping("/404")
    public String notFound(Model model) {
        model.addAttribute("titulo", "Página no encontrada");
        model.addAttribute("mensaje", "La página que estás buscando no existe o fue movida.");
        return "404";
    }

    @GetMapping("/403")
    public String accessDenied(Model model) {
        model.addAttribute("titulo", "Acceso denegado");
        model.addAttribute("mensaje", "No tenés los permisos necesarios para acceder a esta sección.");
        return "403";
    }
}
