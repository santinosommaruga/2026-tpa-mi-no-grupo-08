package ar.edu.utn.frba.ddsi.frontendserver.controllers.advice;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Agrega "usuarioActual" al modelo de todas las vistas, a partir de los datos que
 * el login (CustomAuthProvider y GoogleAuthController) guarda en la sesión.
 * Así la topbar y los paneles no tienen que repetir esta lógica en cada controller.
 *
 * El id del donante / de la entidad se toma de la sesión ("idDonante" / "idEntidadBeneficiaria"),
 * donde lo tiene que guardar el login cuando el token lo traiga. Mientras tanto, para probar,
 * se puede fijar con donatrack.dev.id-donante / donatrack.dev.id-entidad (vacío = sin vincular).
 */
@ControllerAdvice
public class UsuarioActualAdvice {
    private final Long idDonantePrueba;
    private final Long idEntidadPrueba;

    public UsuarioActualAdvice(@Value("${donatrack.dev.id-donante:#{null}}") Long idDonantePrueba,
                               @Value("${donatrack.dev.id-entidad:#{null}}") Long idEntidadPrueba) {
        this.idDonantePrueba = idDonantePrueba;
        this.idEntidadPrueba = idEntidadPrueba;
    }

    @ModelAttribute("usuarioActual")
    public UsuarioActualDTO usuarioActual(HttpSession session) {
        if (session == null) return null;
        Object username = session.getAttribute("username");
        if (username == null) return null;

        Object nombreAttr = session.getAttribute("nombre");
        String nombre = (nombreAttr != null && !nombreAttr.toString().isBlank())
            ? nombreAttr.toString()
            : username.toString();
        Object rol = session.getAttribute("rol");
        return new UsuarioActualDTO(nombre, iniciales(nombre), rol != null ? rol.toString() : null,
                idDe(session, "idDonante", idDonantePrueba),
                idDe(session, "idEntidadBeneficiaria", idEntidadPrueba));
    }

    private Long idDe(HttpSession session, String atributo, Long valorDePrueba) {
        Object valor = session.getAttribute(atributo);
        if (valor instanceof Number n) return n.longValue();
        if (valor != null) {
            try {
                return Long.valueOf(valor.toString());
            } catch (NumberFormatException e) {
                return valorDePrueba;
            }
        }
        return valorDePrueba;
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
