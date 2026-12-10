package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RecepcionForm;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.NotificacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.RecepcionService;
import ar.edu.utn.frba.ddsi.frontendserver.services.ResumenEntregasService;
import ar.edu.utn.frba.ddsi.frontendserver.services.SeguimientoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/entidad")
public class EntidadController {
    private static final Set<String> ESTADOS = Set.of("PENDIENTE", "EN_TRASLADO", "ENTREGADA", "NO_RECIBIDA");

    private final RecepcionService recepcionService;
    private final SeguimientoService seguimientoService;
    private final ResumenEntregasService resumenEntregasService;
    private final DonacionesService donacionesService;
    private final String logisticaWsUrl;
    private final NotificacionesService notificacionesService;

    public EntidadController(RecepcionService recepcionService,
                             SeguimientoService seguimientoService,
                             ResumenEntregasService resumenEntregasService,
                             DonacionesService donacionesService,
                             NotificacionesService notificacionesService,
                             @Value("${logisticas.ws.url:http://localhost:8083/ws-logistica}") String logisticaWsUrl) {
        this.recepcionService = recepcionService;
        this.seguimientoService = seguimientoService;
        this.resumenEntregasService = resumenEntregasService;
        this.donacionesService = donacionesService;
        this.logisticaWsUrl = logisticaWsUrl;
        this.notificacionesService = notificacionesService;
    }

    @ModelAttribute("rol")
    public String rol() {
        return "entidad";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("titulo", "Dashboard · Entidad Beneficiaria");
        model.addAttribute("paginaActiva", "dashboard");
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/dashboard";
        try {
            model.addAttribute("resumen", resumenEntregasService.deLaEntidad(idEntidad));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/dashboard";
    }

    @GetMapping("/necesidades")
    public String necesidades(Model model) {
        model.addAttribute("titulo", "Registro de Necesidades");
        model.addAttribute("paginaActiva", "necesidades");
        model.addAttribute("necesidadForm", new NecesidadForm());

        model.addAttribute("plazosSolicitud", List.of("SEMANAL", "QUINCENAL", "MENSUAL", "BIMESTRAL", "TRIMESTRAL", "SEMESTRAL", "ANUAL"));

        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/necesidades";

        try {
            List<NecesidadDTO> lista = donacionesService.necesidades();
            model.addAttribute("necesidades", lista);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        try {
            model.addAttribute("categorias", donacionesService.categorias());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("categorias", List.of());
            model.addAttribute("errorCategorias", e.getMessage());
        }
        try {
            model.addAttribute("subcategorias", donacionesService.todasLasSubcategorias());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("subcategorias", List.of());
        }
        try {
            EntidadBeneficiariaDTO entidad = donacionesService.entidad(idEntidad);
            model.addAttribute("entidad", entidad);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("entidad", null);
        }
        try {
            List<RepresentanteDTO> listaReps = donacionesService.listarRepresentantesDeEntidad(idEntidad);
            model.addAttribute("representantes", listaReps != null ? listaReps : List.of());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("representantes", List.of());
        }

        return "entidad/necesidades";
    }

    @PostMapping("/necesidades")
    @ResponseBody
    public ResponseEntity<?> registrarNecesidad(@RequestBody(required = false) Map<String, Object> body,
                                                HttpServletRequest request,
                                                Model model) {
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) {
            Map<String, Object> errMap = new HashMap<>();
            errMap.put("error", "Tu usuario todavía no está vinculado a una entidad beneficiaria.");
            return ResponseEntity.badRequest().body(errMap);
        }
        try {
            if (body == null || body.isEmpty()) {
                body = new HashMap<>();
                String tipo = request.getParameter("tipo-nec");
                String periodo = request.getParameter("periodo");
                String dir = request.getParameter("n-dir");
                body.put("tipoSolicitud", "extraordinaria".equalsIgnoreCase(tipo) ? "EXTRAORDINARIO" : "RECURRENTE");
                body.put("plazo", periodo);
                body.put("direccion", dir);
            }
            donacionesService.registrarSolicitudYNecesidades(idEntidad, body);
            Map<String, Object> successMap = new HashMap<>();
            successMap.put("mensaje", "Necesidad registrada correctamente.");
            return ResponseEntity.ok(successMap);
        } catch (Exception e) {
            Map<String, Object> errMap = new HashMap<>();
            String msg = (e.getMessage() != null && !e.getMessage().isBlank()) ? e.getMessage() : "Error al registrar la necesidad.";
            errMap.put("error", msg);
            return ResponseEntity.status(500).body(errMap);
        }
    }

    // ---- SECCIÓN CONTACTOS / REPRESENTANTES ----

    @GetMapping("/representantes")
    public String representantes(Model model) {
        model.addAttribute("titulo", "Contactos de la Entidad");
        model.addAttribute("paginaActiva", "representantes");
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/representantes";

        try {
            List<RepresentanteDTO> lista = donacionesService.listarRepresentantesDeEntidad(idEntidad);
            model.addAttribute("representantes", lista != null ? lista : List.of());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("representantes", List.of());
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/representantes";
    }

    @PostMapping("/representantes/crear")
    @ResponseBody
    public ResponseEntity<?> crearRepresentante(@RequestBody Map<String, String> body, Model model) {
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Tu usuario todavía no está vinculado a una entidad beneficiaria."));
        }
        String nombre = body.get("nombre");
        String telefono = body.get("telefono");
        String mail = body.get("mail");
        String whatsapp = body.get("whatsapp");
        String tipoContacto = body.get("tipoContactoPreferido");

        if (nombre == null || nombre.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El contacto debe tener un nombre."));
        }
        boolean tieneTel = telefono != null && !telefono.trim().isEmpty();
        boolean tieneMail = mail != null && !mail.trim().isEmpty();
        boolean tieneWsp = whatsapp != null && !whatsapp.trim().isEmpty();
        if (!tieneTel && !tieneMail) {
            return ResponseEntity.badRequest().body(Map.of("error", "El contacto debe tener o un teléfono o un correo electrónico (o ambos)."));
        }
        if ("MAIL".equalsIgnoreCase(tipoContacto) && !tieneMail) {
            return ResponseEntity.badRequest().body(Map.of("error", "El tipo de contacto preferido es Mail, pero no ingresaste un correo electrónico."));
        }
        if ("TELEFONO".equalsIgnoreCase(tipoContacto) && !tieneTel) {
            return ResponseEntity.badRequest().body(Map.of("error", "El tipo de contacto preferido es Teléfono, pero no ingresaste un número de teléfono."));
        }
        if ("WHATSAPP".equalsIgnoreCase(tipoContacto) && !tieneWsp) {
            return ResponseEntity.badRequest().body(Map.of("error", "El tipo de contacto preferido es WhatsApp, pero no ingresaste un número de WhatsApp."));
        }

        try {
            RepresentanteDTO rep = donacionesService.crearRepresentante(idEntidad, nombre, telefono, mail, whatsapp, tipoContacto);
            return ResponseEntity.ok(rep);
        } catch (Exception e) {
            Map<String, Object> errMap = new HashMap<>(); errMap.put("error", e.getMessage() != null ? e.getMessage() : "Error al guardar el contacto."); return ResponseEntity.status(500).body(errMap);
        }
    }

    @PutMapping("/representantes/{id}")
    @ResponseBody
    public ResponseEntity<?> actualizarRepresentante(@PathVariable Long id, @RequestBody Map<String, String> body, Model model) {
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Tu usuario todavía no está vinculado a una entidad beneficiaria."));
        }
        String nombre = body.get("nombre");
        String telefono = body.get("telefono");
        String mail = body.get("mail");
        String whatsapp = body.get("whatsapp");
        String tipoContacto = body.get("tipoContactoPreferido");

        if (nombre == null || nombre.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El contacto debe tener un nombre."));
        }
        boolean tieneTel = telefono != null && !telefono.trim().isEmpty();
        boolean tieneMail = mail != null && !mail.trim().isEmpty();
        boolean tieneWsp = whatsapp != null && !whatsapp.trim().isEmpty();
        if (!tieneTel && !tieneMail) {
            return ResponseEntity.badRequest().body(Map.of("error", "El contacto debe tener o un teléfono o un correo electrónico (o ambos)."));
        }
        if ("MAIL".equalsIgnoreCase(tipoContacto) && !tieneMail) {
            return ResponseEntity.badRequest().body(Map.of("error", "El tipo de contacto preferido es Mail, pero no ingresaste un correo electrónico."));
        }
        if ("TELEFONO".equalsIgnoreCase(tipoContacto) && !tieneTel) {
            return ResponseEntity.badRequest().body(Map.of("error", "El tipo de contacto preferido es Teléfono, pero no ingresaste un número de teléfono."));
        }
        if ("WHATSAPP".equalsIgnoreCase(tipoContacto) && !tieneWsp) {
            return ResponseEntity.badRequest().body(Map.of("error", "El tipo de contacto preferido es WhatsApp, pero no ingresaste un número de WhatsApp."));
        }

        try {
            RepresentanteDTO rep = donacionesService.actualizarRepresentante(id, idEntidad, nombre, telefono, mail, whatsapp, tipoContacto);
            return ResponseEntity.ok(rep);
        } catch (Exception e) {
            Map<String, Object> errMap = new HashMap<>(); errMap.put("error", e.getMessage() != null ? e.getMessage() : "Error al actualizar el contacto."); return ResponseEntity.status(500).body(errMap);
        }
    }

    @DeleteMapping("/representantes/{id}")
    @ResponseBody
    public ResponseEntity<?> eliminarRepresentante(@PathVariable Long id, Model model) {
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Tu usuario todavía no está vinculado a una entidad beneficiaria."));
        }
        try {
            donacionesService.eliminarRepresentante(id);
            return ResponseEntity.ok(Map.of("mensaje", "Representante eliminado con éxito."));
        } catch (Exception e) {
            Map<String, Object> errMap = new HashMap<>(); errMap.put("error", e.getMessage() != null ? e.getMessage() : "Error al eliminar el contacto."); return ResponseEntity.status(500).body(errMap);
        }
    }

    @GetMapping("/estado-necesidades")
    public String estadoNecesidades(Model model) {
        model.addAttribute("titulo", "Ver Necesidades");
        model.addAttribute("paginaActiva", "estado-necesidades");
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/estado-necesidades";
        try {
            // Solo las necesidades de la entidad logueada
            List<NecesidadDTO> lista = donacionesService.necesidades().stream()
                .filter(n -> n.solicitudResponse() != null
                    && idEntidad.equals(n.solicitudResponse().idEntidadBeneficiaria()))
                .toList();
            model.addAttribute("necesidades", lista);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/estado-necesidades";
    }

    @GetMapping("/donaciones-asignadas")
    public String donacionesAsignadas(Model model) {
        model.addAttribute("titulo", "Donaciones Asignadas");
        model.addAttribute("paginaActiva", "donaciones-asignadas");
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/donaciones-asignadas";
        try {
            model.addAttribute("entregas", recepcionService.entregasDeLaEntidad(idEntidad, null));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/donaciones-asignadas";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model) {
        model.addAttribute("titulo", "Notificaciones");
        model.addAttribute("paginaActiva", "notificaciones");
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/notificaciones";
        try {
            EntidadBeneficiariaDTO entidad = donacionesService.entidad(idEntidad);
            if (entidad != null && entidad.representantes() != null && !entidad.representantes().isEmpty()) {
                String mail = entidad.representantes().get(0).mail();
                model.addAttribute("notificaciones", notificacionesService.notificacionesDelUsuario(mail));
            }
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/notificaciones";
    }

    @GetMapping("/seguimiento")
    public String seguimiento(Model model) {
        model.addAttribute("titulo", "Seguimiento de Entregas");
        model.addAttribute("paginaActiva", "seguimiento");
        model.addAttribute("logisticaWsUrl", logisticaWsUrl);
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/seguimiento";
        try {
            model.addAttribute("seguimientos", seguimientoService.entregasEnCaminoDeLaEntidad(idEntidad));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/seguimiento";
    }

    private Long idEntidad(Model model) {
        UsuarioActualDTO usuario = (UsuarioActualDTO) model.getAttribute("usuarioActual");
        Long id = usuario == null ? null : usuario.idEntidadBeneficiaria();
        model.addAttribute("sinVincular", id == null);
        return id;
    }

    private void mostrarError(Model model, String mensaje) {
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("tipoMensaje", "danger");
    }
}
