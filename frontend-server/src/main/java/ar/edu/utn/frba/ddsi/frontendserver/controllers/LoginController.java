package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.services.impl.AutenticacionApiService;
import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontendserver.utils.JwtClaimsReader;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import org.springframework.security.core.context.SecurityContext;
import java.util.ArrayList;

import java.util.List;

@Controller
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);
    private final WebApiCallerService webApiCallerService;
    private final AutenticacionApiService autenticacionApiService;
    private final JwtClaimsReader jwtClaimsReader;

    public LoginController(WebApiCallerService webApiCallerService,
                           AutenticacionApiService autenticacionApiService,
                           JwtClaimsReader jwtClaimsReader) {
        this.webApiCallerService = webApiCallerService;
        this.autenticacionApiService = autenticacionApiService;
        this.jwtClaimsReader = jwtClaimsReader;
    }

    @GetMapping("/login")
    public String login(Model model, Authentication authentication, HttpSession session) {
        if (isUserAuthenticated(authentication, session)) {
            return getRedirectForLoggedInUser(authentication, session);
        }

        try {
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

        return "login";
    }

    /**
     * Link del mail de bienvenida. Guarda el token en la sesión y redirige,
     * así el token deja de verse en la barra de direcciones y en el historial.
     * Todavía no loguea a nadie: eso pasa recién cuando autenticación acepta el token.
     */
    @GetMapping("/activar")
    public String activar(@RequestParam("token") String token, HttpSession session) {
        session.setAttribute("tokenActivacion", token);
        return "redirect:/set-password";
    }

    @GetMapping("/set-password")
    public String setPasswordForm(Model model, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null && session.getAttribute("tokenActivacion") == null) {
            return "redirect:/login?unauthorized";
        }
        model.addAttribute("username", username);
        model.addAttribute("nombre", session.getAttribute("nombre"));
        return "set-password";
    }

    @PostMapping("/set-password")
    public String setPasswordSubmit(@RequestParam("password") String password,
                                    @RequestParam("confirmPassword") String confirmPassword,
                                    HttpServletRequest request,
                                    HttpSession session,
                                    Model model) {
        String tokenActivacion = (String) session.getAttribute("tokenActivacion");
        String username = (String) session.getAttribute("username");
        if (tokenActivacion == null && username == null) {
            return "redirect:/login?unauthorized";
        }

        String error = null;
        if (password == null || password.isBlank() || !password.equals(confirmPassword)) {
            error = "Las contraseñas no coinciden o están vacías.";
        } else if (password.length() < 6) {
            error = "La contraseña debe contener al menos 6 caracteres.";
        }
        if (error != null) {
            return volverAlFormulario(model, session, error);
        }

        String rol;
        if (tokenActivacion != null) {
            // Viene del mail: autenticación valida el token (24 h, un solo uso) y devuelve los tokens de login
            AuthResponse auth = autenticacionApiService.activarCuenta(tokenActivacion, password);
            session.removeAttribute("tokenActivacion");
            if (auth == null || auth.getAccessToken() == null) {
                model.addAttribute("error", "El link venció o ya se usó. Ingresá con la contraseña temporal que vino en el mail.");
                return "set-password";
            }
            rol = iniciarSesion(auth, request);
        } else {
            // Ya estaba logueado: cambia la clave del usuario de su token
            String accessToken = (String) session.getAttribute("accessToken");
            if (accessToken == null || !autenticacionApiService.cambiarPassword(accessToken, password)) {
                return volverAlFormulario(model, session, "No se pudo actualizar la contraseña en el servidor de autenticación.");
            }
            rol = (String) session.getAttribute("rol");
        }

        log.info("Contraseña definida para {}", request.getSession().getAttribute("username"));
        if ("ENTIDAD".equalsIgnoreCase(rol)) return "redirect:/entidad/dashboard?password_updated=true";
        if ("ADMIN".equalsIgnoreCase(rol)) return "redirect:/admin/dashboard?password_updated=true";
        return "redirect:/donante/dashboard?password_updated=true";
    }

    private String volverAlFormulario(Model model, HttpSession session, String error) {
        model.addAttribute("error", error);
        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("nombre", session.getAttribute("nombre"));
        return "set-password";
    }

    // Arma la sesión del front con los tokens que devolvió autenticación, igual que el login con clave
    private String iniciarSesion(AuthResponse auth, HttpServletRequest request) {
        request.changeSessionId(); // id de sesión nuevo al loguearse: evita la fijación de sesión
        HttpSession session = request.getSession();
        Claims claims = jwtClaimsReader.leerClaims(auth.getAccessToken());
        String mail = claims.getSubject();
        String rol = jwtClaimsReader.obtenerRol(claims);
        List<String> permisos = jwtClaimsReader.obtenerPermisos(claims);

        session.setAttribute("accessToken", auth.getAccessToken());
        session.setAttribute("refreshToken", auth.getRefreshToken());
        session.setAttribute("username", mail);
        session.setAttribute("mail", mail);
        session.setAttribute("nombre", auth.getNombre());
        session.setAttribute("rol", rol);
        session.setAttribute("permisos", permisos);
        session.setAttribute("idDonante", jwtClaimsReader.obtenerDonanteId(claims));
        session.setAttribute("idEntidadBeneficiaria", jwtClaimsReader.obtenerEntidadId(claims));
        session.setAttribute("idRepartidor", jwtClaimsReader.obtenerRepartidorId(claims));

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (rol != null && !rol.isBlank()) authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
        if (permisos != null) permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(new UsernamePasswordAuthenticationToken(mail, null, authorities));
        SecurityContextHolder.setContext(contexto);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, contexto);
        return rol;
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
        String rol = (String) session.getAttribute("rol");
        if (rol == null && authentication != null) {
            rol = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(a -> a.startsWith("ROLE_"))
                    .findFirst()
                    .orElse("ROLE_DONANTE")
                    .replace("ROLE_", "");
        }
        if ("ADMIN".equalsIgnoreCase(rol)) return "redirect:/admin/dashboard";
        if ("ENTIDAD".equalsIgnoreCase(rol)) return "redirect:/entidad/dashboard";
        if ("REPARTIDOR".equalsIgnoreCase(rol)) return "redirect:/chofer/ruta";
        return "redirect:/donante/dashboard";
    }
}
