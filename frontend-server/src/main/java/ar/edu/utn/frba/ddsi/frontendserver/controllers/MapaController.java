package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class MapaController {

    @GetMapping("/mapa/{idRuta}")
    public String mapa(@PathVariable String idRuta, HttpSession session) {
        String rol = (String) session.getAttribute("rol");
        if ("ENTIDAD".equalsIgnoreCase(rol)) {
            return "redirect:/entidad/seguimiento";
        }
        if ("DONANTE".equalsIgnoreCase(rol)) {
            return "redirect:/donante/seguimiento";
        }
        if ("REPARTIDOR".equalsIgnoreCase(rol)) {
            return "redirect:/chofer/ruta";
        }
        if ("ADMIN".equalsIgnoreCase(rol)) {
            return "redirect:/admin/camiones";
        }
        return "redirect:/";
    }
}
