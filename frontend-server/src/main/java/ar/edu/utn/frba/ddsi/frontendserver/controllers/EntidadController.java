package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RecepcionForm;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.RecepcionService;
import ar.edu.utn.frba.ddsi.frontendserver.services.ResumenEntregasService;
import ar.edu.utn.frba.ddsi.frontendserver.services.SeguimientoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ar.edu.utn.frba.ddsi.frontendserver.services.NotificacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;

import java.util.List;
import java.util.Map;
import java.util.Set;

// Pantallas de la entidad beneficiaria. Si el usuario no tiene una entidad asociada se muestra el aviso (sinVincular)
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
        if (!model.containsAttribute("necesidadForm")) {
            model.addAttribute("necesidadForm", new NecesidadForm());
        }
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/necesidades";
        try {
            model.addAttribute("subcategorias", donacionesService.todasLasSubcategorias());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("subcategorias", List.of());
            model.addAttribute("errorServicio", e.getMessage());
        }
        try {
            List<NecesidadDTO> lista = donacionesService.necesidades();
            model.addAttribute("necesidades", lista);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "entidad/necesidades";
    }

    @PostMapping("/necesidades")
    public String registrarNecesidad(@ModelAttribute("necesidadForm") NecesidadForm form,
                                     Model model, RedirectAttributes redirectAttributes) {
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "redirect:/entidad/necesidades";
        if (form.getIdSubcategoria() == null || form.getDescripcion() == null
                || form.getDescripcion().isBlank() || form.getCantidad() <= 0
                || form.getUnidad() == null || form.getUnidad().isBlank()
                || form.getTipoSolicitud() == null || form.getTipoSolicitud().isBlank()
                || form.getPlazo() == null || form.getPlazo().isBlank()) {
            redirectAttributes.addFlashAttribute("mensaje", "Completá los datos obligatorios de la necesidad.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            redirectAttributes.addFlashAttribute("necesidadForm", form);
            return "redirect:/entidad/necesidades";
        }
        String plazo = "EXTRAORDINARIO".equals(form.getTipoSolicitud())
                ? "INMEDIATO" : form.getPlazo();
        var request = Map.of(
            "solicitudRequest", Map.of(
                "tipoSolicitud", form.getTipoSolicitud(),
                "idEntidadBeneficiaria", idEntidad,
                "plazo", plazo
            ),
            "subcategoriaRequest", Map.of("idSubcategoria", form.getIdSubcategoria()),
            "descripcion", form.getDescripcion(),
            "cantidad", form.getCantidad(),
            "unidad", form.getUnidad()
        );
        try {
            donacionesService.crearNecesidad(request);
            redirectAttributes.addFlashAttribute("mensaje", "Necesidad registrada correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            redirectAttributes.addFlashAttribute("necesidadForm", form);
        }
        return "redirect:/entidad/necesidades";
    }

    @GetMapping("/donaciones-asignadas")
    public String donacionesAsignadas(@RequestParam(required = false) String estado, Model model) {
        model.addAttribute("titulo", "Donaciones Asignadas");
        model.addAttribute("paginaActiva", "donaciones-asignadas");
        String filtro = estado != null && ESTADOS.contains(estado) ? estado : null;
        model.addAttribute("estadoFiltro", filtro);
        Long idEntidad = idEntidad(model);
        if (idEntidad == null) return "entidad/donaciones-asignadas";
        try {
            model.addAttribute("entregas", recepcionService.entregasDeLaEntidad(idEntidad, filtro));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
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
        model.addAttribute("paginaActiva", "confirmar-recepcion");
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
            if (!entidad.representantes().isEmpty()) {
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
