package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.MiDonacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
    public String donacionesAsignadas(@RequestParam(required = false) String estado, Model model) {
        model.addAttribute("titulo", "Donaciones Asignadas");
        model.addAttribute("paginaActiva", "donaciones-asignadas");
        String filtro = estado != null && ESTADOS.contains(estado) ? estado : null;
        model.addAttribute("estadoFiltro", filtro);
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/donaciones-asignadas";
        List<EntregaDTO> entregas = List.of();
        try {
            entregas = recepcionService.entregasDeLaEntidad(idEntidad, filtro);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        model.addAttribute("entregas", entregas);

        List<MiDonacionDTO> donacionesSinEntrega = List.of();
        if (filtro == null || "PENDIENTE".equals(filtro)) {
            try {
                Set<Long> idsDonacionesConEntrega = entregas.stream()
                        .map(EntregaDTO::idDonacion)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                donacionesSinEntrega = donacionesService.donacionesAsignadasAEntidad(idEntidad).stream()
                        .filter(donacion -> !idsDonacionesConEntrega.contains(donacion.idDonacionSegmentada()))
                        .toList();
            } catch (ApiException | ServicioNoDisponibleException e) {
                model.addAttribute("errorServicio", e.getMessage());
            }
        }
        model.addAttribute("donacionesSinEntrega", donacionesSinEntrega);
        return "entidad/donaciones-asignadas";
    }

    @GetMapping("/confirmar-recepcion")
    public String confirmarRecepcion(@RequestParam(name = "entrega", required = false) String idEntrega,
                                     Model model, RedirectAttributes redirectAttributes) {
        Long idEntidad = idEntidad(model);
        if (idEntidad != null && idEntrega == null) {
            redirectAttributes.addFlashAttribute("mensaje", "Elegí la entrega que querés confirmar.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "info");
            return "redirect:/entidad/donaciones-asignadas?estado=EN_TRASLADO";
        }
        model.addAttribute("recepcion", new RecepcionForm());
        return vistaRecepcion(model, idEntrega, idEntidad, redirectAttributes);
    }

    @PostMapping("/confirmar-recepcion/{idEntrega}")
    public String registrarRecepcion(@PathVariable String idEntrega,
                                     @ModelAttribute("recepcion") RecepcionForm form,
                                     BindingResult bindingResult,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return vistaRecepcion(model, idEntrega, null, redirectAttributes);
        try {
            if (form.noRecibida()) {
                recepcionService.informarNoRecibida(idEntrega, idEntidad, form.getMotivo());
                redirectAttributes.addFlashAttribute("mensaje", "Informaste que la entrega no llegó. La administración va a revisar el caso.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "info");
            } else {
                recepcionService.confirmarRecepcion(idEntrega, idEntidad, form.getFotos());
                redirectAttributes.addFlashAttribute("mensaje", "Recepción confirmada. ¡Gracias! Se notificó a la persona donante.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            }
            return "redirect:/entidad/donaciones-asignadas";
        } catch (ValidationException e) {
            if (e.hasFieldErrors()) {
                e.getFieldErrors().forEach((campo, error) -> bindingResult.rejectValue(campo, "error." + campo, error));
            } else {
                mostrarError(model, e.getMessage());
            }
        } catch (ApiException | ServicioNoDisponibleException e) {
            mostrarError(model, e.getMessage());
        }
        return vistaRecepcion(model, idEntrega, idEntidad, redirectAttributes);
    }

    private String vistaRecepcion(Model model, String idEntrega, Long idEntidad, RedirectAttributes redirectAttributes) {
        model.addAttribute("titulo", "Confirmación de Recepción");
        // Se llega desde "Donaciones asignadas": queda marcada esa sección del menú
        model.addAttribute("paginaActiva", "donaciones-asignadas");
        if (idEntidad == null) return "entidad/confirmar-recepcion";
        try {
            model.addAttribute("entrega", recepcionService.entregaDeLaEntidad(idEntrega, idEntidad));
        } catch (ApiException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/entidad/donaciones-asignadas";
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/confirmar-recepcion";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model) {
        model.addAttribute("titulo", "Notificaciones");
        model.addAttribute("paginaActiva", "notificaciones");
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/notificaciones";
        try {
            EntidadBeneficiariaDTO entidad = donacionesService.entidad(idEntidad);
            if (entidad != null) {
                // Logística le avisa a la entidad por UNO de sus contactos (el preferido de cualquier representante,
                // o el teléfono de la entidad): se buscan los avisos de todos para que ninguno quede afuera
                List<String> contactos = new ArrayList<>();
                contactos.add(entidad.telefono());
                if (entidad.representantes() != null) {
                    entidad.representantes().stream().filter(Objects::nonNull).forEach(r -> {
                        contactos.add(r.mail());
                        contactos.add(r.telefono());
                        contactos.add(r.whatsapp());
                    });
                }
                model.addAttribute("notificaciones", notificacionesService.notificacionesDe(contactos));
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