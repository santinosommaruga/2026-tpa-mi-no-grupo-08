package ar.edu.utn.frba.ddsi.frontendserver.controllers.advice;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Agrega "usuarioActual" al modelo de todas las vistas, a partir de los datos que
 * el login (CustomAuthProvider y GoogleAuthController) guarda en la sesión.
 * Así la topbar no tiene que repetir esta lógica en cada controller.
 */
@ControllerAdvice
public class UsuarioActualAdvice {

    @ModelAttribute("usuarioActual")
    public UsuarioActualDTO usuarioActual(HttpSession session) {
        if (session == null) return null;
        Object username = session.getAttribute("username");
        if (username == null) return null;

        String nombre = username.toString();
        Object rol = session.getAttribute("rol");
        return new UsuarioActualDTO(nombre, iniciales(nombre), rol != null ? rol.toString() : null);
    }

    // "Ana García" -> "AG", "comedor@mail.com" -> "CO"
    private String iniciales(String nombre) {
        String limpio = nombre.contains("@") ? nombre.substring(0, nombre.indexOf('@')) : nombre;
        String[] partes = limpio.trim().split("\\s+");
        if (partes.length >= 2) {
            return ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase();
        }
        return limpio.substring(0, Math.min(2, limpio.length())).toUpperCase();
    }
}
