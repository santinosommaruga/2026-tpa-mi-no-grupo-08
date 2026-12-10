package ar.edu.utn.frba.ddsi.frontendserver.controllers.advice;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Carga "usuarioActual" en todas las vistas con lo que el login guardó en la sesión
@ControllerAdvice
public class UsuarioActualAdvice {

    @ModelAttribute("usuarioActual")
    public UsuarioActualDTO usuarioActual(HttpSession session) {
        if (session == null) return null;
        Object username = session.getAttribute("username");
        if (username == null) return null;

        Object nombreAttr = session.getAttribute("nombre");
        String nombre = (nombreAttr != null && !nombreAttr.toString().isBlank())
                ? nombreAttr.toString()
                : null;
        Object rol = session.getAttribute("rol");
        return new UsuarioActualDTO(nombre, iniciales(nombre != null ? nombre : username.toString()), rol != null ? rol.toString() : null,
                idDe(session, "idDonante"),
                idDe(session, "idEntidadBeneficiaria"),
                idDe(session, "idRepartidor"));
    }

    // null si el usuario no está vinculado a un donante / entidad
    private Long idDe(HttpSession session, String atributo) {
        Object valor = session.getAttribute(atributo);
        if (valor instanceof Number n) return n.longValue();
        if (valor == null) return null;
        try {
            return Long.valueOf(valor.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // "Ana García" -> "AG", "comedor@mail.com" -> "CO"
    private String iniciales(String nombre) {
        String limpio = nombre.contains("@") ? nombre.substring(0, nombre.indexOf('@')) : nombre;
        String[] partes = limpio.trim().split("\s+");
        if (partes.length >= 2) {
            return ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase();
        }
        return limpio.substring(0, Math.min(2, limpio.length())).toUpperCase();
    }
}
