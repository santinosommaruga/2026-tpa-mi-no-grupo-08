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
     * Enlace de acceso autogenerado por token JWT.
     * Autentica automáticamente al usuario en la sesión de Spring Security
     * y lo redirige al flujo único de seteo de contraseña.
     */
    @GetMapping("/login/token")
    public String autologinConToken(@RequestParam("token") String token,
                                    HttpServletRequest request,
                                    HttpSession session) {
        try {
            Claims claims = jwtClaimsReader.leerClaims(token);
            String username = claims.getSubject();
            String rol = jwtClaimsReader.obtenerRol(claims);
            Long idDonante = jwtClaimsReader.obtenerDonanteId(claims);
            Long idEntidad = jwtClaimsReader.obtenerEntidadId(claims);

            if (username == null || username.isBlank()) {
                return "redirect:/login?error=token_invalido";
            }

            if (rol == null || rol.isBlank()) rol = "DONANTE";

            String nombre = username.contains("@") ? username.substring(0, username.indexOf("@")) : username;

            // Establecer sesión HTTP
            session.setAttribute("accessToken", token);
            session.setAttribute("username", username);
            session.setAttribute("mail", username);
            session.setAttribute("nombre", nombre);
            session.setAttribute("rol", rol.toUpperCase());
            if (idDonante != null) session.setAttribute("idDonante", idDonante);
            if (idEntidad != null) session.setAttribute("idEntidadBeneficiaria", idEntidad);

            // Autenticación automática en el contexto de Spring Security
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + rol.toUpperCase()));
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authToken);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());

            log.info("Autologin exitoso vía enlace de token para usuario: {}", username);

            // Redireccionar al flujo de seteo de contraseña
            return "redirect:/set-password";
        } catch (Exception e) {
            log.error("Error al autenticar token de acceso directo: {}", e.getMessage());
            return "redirect:/login?error=token_invalido";
        }
    }

    @GetMapping("/set-password")
    public String setPasswordForm(Model model, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login?unauthorized";
        }
        model.addAttribute("username", username);
        model.addAttribute("nombre", session.getAttribute("nombre"));
        return "set-password";
    }

    @PostMapping("/set-password")
    public String setPasswordSubmit(@RequestParam("password") String password,
                                    @RequestParam("confirmPassword") String confirmPassword,
                                    HttpSession session,
                                    Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login?unauthorized";
        }

        if (password == null || password.isBlank() || !password.equals(confirmPassword)) {
            model.addAttribute("error", "Las contraseñas no coinciden o están vacías.");
            model.addAttribute("username", username);
            model.addAttribute("nombre", session.getAttribute("nombre"));
            return "set-password";
        }

        if (password.length() < 6) {
            model.addAttribute("error", "La contraseña debe contener al menos 6 caracteres.");
            model.addAttribute("username", username);
            model.addAttribute("nombre", session.getAttribute("nombre"));
            return "set-password";
        }

        String accessToken = (String) session.getAttribute("accessToken");
        boolean ok = accessToken != null && autenticacionApiService.cambiarPassword(accessToken, password);

        if (ok) {
            log.info("Contraseña establecida correctamente para {}", username);
            String rol = (String) session.getAttribute("rol");
            if ("ENTIDAD".equalsIgnoreCase(rol)) return "redirect:/entidad/dashboard?password_updated=true";
            if ("ADMIN".equalsIgnoreCase(rol)) return "redirect:/admin/dashboard?password_updated=true";
            return "redirect:/donante/dashboard?password_updated=true";
        } else {
            model.addAttribute("error", "No se pudo actualizar la contraseña en el servidor de autenticación.");
            model.addAttribute("username", username);
            model.addAttribute("nombre", session.getAttribute("nombre"));
            return "set-password";
        }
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
