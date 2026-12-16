package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.impl.AutenticacionApiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);
    private final DonacionesService donacionesService;
    private final AutenticacionApiService autenticacionApiService;

    public HomeController(DonacionesService donacionesService, AutenticacionApiService autenticacionApiService) {
        this.donacionesService = donacionesService;
        this.autenticacionApiService = autenticacionApiService;
    }

    @GetMapping({"/registro", "/templates/registro.html"})
    public String registro() {
        return "registro";
    }

    @GetMapping("/registro-google")
    public String registroGoogle() {
        return "registro-google";
    }

    // Información legal, privacidad y términos: una sola página con tres secciones
    @GetMapping("/legal")
    public String legal() {
        return "legal";
    }

    // Accesos directos a cada sección (los usan el pie de página y las páginas de error)
    @GetMapping("/privacidad")
    public String privacidad() {
        return "redirect:/legal#privacidad";
    }

    @GetMapping("/terminos")
    public String terminos() {
        return "redirect:/legal#terminos";
    }

    // Direcciones viejas con .html: redirigen a la misma sin la extensión (/legal.html -> /legal)
    @GetMapping({"/index.html", "/registro.html", "/registro-google.html", "/legal.html", "/mapa-donaciones.html"})
    public String sinExtensionHtml(HttpServletRequest request) {
        String ruta = request.getRequestURI();
        return "redirect:" + ruta.substring(0, ruta.length() - ".html".length());
    }

    // Mapa público de donaciones (botón "Ver donaciones en camino" de la landing)
    @GetMapping("/mapa-donaciones")
    public String mapaDonaciones() {
        return "mapa-donaciones";
    }

    @PostMapping("/registro/donante")
    public String registrarDonante(@ModelAttribute DonanteForm form, HttpServletRequest request, HttpSession session) {
        String username = form.getMail() != null && !form.getMail().isBlank() ? form.getMail() : "donante@donatrack.org";
        String password = form.getPassword();
        String nombre = form.getNombre() != null ? form.getNombre() : "Donante";
        Long idDonante = null;

        try {
            // 1. Registrar persona donante en la base de datos de donaciones (donatrack -> tabla donante)
            DonanteDTO donante = donacionesService.registrarDonante(form);
            if (donante != null && donante.idDonante() != null) {
                idDonante = donante.idDonante();
                if (donante.nombreORazonSocial() != null && !donante.nombreORazonSocial().isBlank()) {
                    nombre = donante.nombreORazonSocial();
                }
            }
            log.info("Persona donante registrada exitosamente en donaciones-service con ID: {}", idDonante);
        } catch (Exception e) {
            log.error("Error al persistir donante en donaciones-service: {}", e.getMessage());
            return "redirect:/registro?error=donaciones";
        }

        if (idDonante == null) {
            log.warn("No se pudo obtener el ID del donante de donaciones-service.");
            return "redirect:/registro?error=donanteservice";
        }

        String accessToken = null;
        try {
            // 2. Registrar usuario en la base de datos de autenticación (donatrack_auth -> tabla usuario)
            AuthResponse authResponse = autenticacionApiService.registrar(username, password, "DONANTE", idDonante, null);
            if (authResponse != null && authResponse.getAccessToken() != null) {
                accessToken = authResponse.getAccessToken();
            }
            log.info("Usuario donante registrado exitosamente en autenticacion-service para {} con donante_id: {}", username, idDonante);
        } catch (Exception e) {
            log.warn("Aviso al registrar usuario donante en autenticacion-service: {}", e.getMessage());
        }

        // 3. Establecer sesión HTTP y contexto de Spring Security local
        if (accessToken != null) {
            session.setAttribute("accessToken", accessToken);
        }
        session.setAttribute("username", username);
        session.setAttribute("mail", username);
        session.setAttribute("nombre", nombre);
        session.setAttribute("rol", "DONANTE");
        session.setAttribute("idDonante", idDonante);

        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_DONANTE"));
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authToken);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());

        return "redirect:/donante/dashboard";
    }

    @PostMapping("/registro/entidad")
    public String registrarEntidad(@RequestParam("razonSocial") String razonSocial,
                                   @RequestParam(value = "cuit", required = false) String cuit,
                                   @RequestParam(value = "nombreContacto", required = false) String nombreContacto,
                                   @RequestParam(value = "telefono", required = false) String telefono,
                                   @RequestParam("mail") String mail,
                                   @RequestParam(value = "password", required = false) String password,
                                   @RequestParam(value = "direccion", required = false) String direccion,
                                   @RequestParam(value = "latitud", required = false) Double latitud,
                                   @RequestParam(value = "longitud", required = false) Double longitud,
                                   HttpServletRequest request,
                                   HttpSession session) {
        String username = mail != null && !mail.isBlank() ? mail : "entidad@donatrack.org";
        String nombre = razonSocial != null && !razonSocial.isBlank() ? razonSocial : "Entidad Beneficiaria";
        Long idEntidad = null;

        try {
            // 1. Registrar Entidad Beneficiaria en la base de datos de donaciones (donatrack -> tabla entidad_beneficiaria)
            EntidadBeneficiariaDTO entidad = donacionesService.registrarEntidad(razonSocial, direccion, telefono, mail, latitud, longitud);
            if (entidad != null && entidad.idEntidadBeneficiaria() != null) {
                idEntidad = entidad.idEntidadBeneficiaria();
                if (entidad.razonSocial() != null && !entidad.razonSocial().isBlank()) {
                    nombre = entidad.razonSocial();
                }
            }
            log.info("Entidad Beneficiaria registrada exitosamente en donaciones-service con ID: {}", idEntidad);
        } catch (Exception e) {
            log.error("Error al registrar entidad beneficiaria en donaciones-service: {}", e.getMessage());
            return "redirect:/registro?error=donaciones";
        }

        if (idEntidad == null) {
            log.warn("No se pudo obtener el idEntidadBeneficiaria de donaciones-service.");
            return "redirect:/registro?error=entidadservice";
        }

        String accessToken = null;
        try {
            // 2. Registrar usuario en la base de datos de autenticación (donatrack_auth -> tabla usuario)
            AuthResponse authResponse = autenticacionApiService.registrar(username, password, "ENTIDAD", null, idEntidad);
            if (authResponse != null && authResponse.getAccessToken() != null) {
                accessToken = authResponse.getAccessToken();
            }
            log.info("Usuario entidad registrado exitosamente en autenticacion-service para {} con entidad_id: {}", username, idEntidad);
        } catch (Exception e) {
            log.warn("Aviso al registrar usuario entidad en autenticacion-service: {}", e.getMessage());
        }

        // 3. Establecer sesión HTTP y contexto de Spring Security local
        if (accessToken != null) {
            session.setAttribute("accessToken", accessToken);
        }
        session.setAttribute("username", username);
        session.setAttribute("mail", username);
        session.setAttribute("nombre", nombre);
        session.setAttribute("rol", "ENTIDAD");
        session.setAttribute("idEntidadBeneficiaria", idEntidad);

        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ENTIDAD"));
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authToken);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());

        return "redirect:/entidad/dashboard";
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
