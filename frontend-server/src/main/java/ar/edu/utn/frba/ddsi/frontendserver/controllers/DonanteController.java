package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.IncentivosDonanteService;
import ar.edu.utn.frba.ddsi.frontendserver.services.ResumenEntregasService;
import ar.edu.utn.frba.ddsi.frontendserver.services.SeguimientoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ar.edu.utn.frba.ddsi.frontendserver.services.NotificacionesService;

import java.util.List;

// Pantallas del donante. Si el usuario no tiene un donante asociado se muestra el aviso (sinVincular)
@Controller
@RequestMapping("/donante")
public class DonanteController {

    private final IncentivosDonanteService incentivosService;
    private final SeguimientoService seguimientoService;
    private final ResumenEntregasService resumenEntregasService;
    private final DonacionesService donacionesService;
    private final String logisticaWsUrl;
    private final NotificacionesService notificacionesService;

    public DonanteController(IncentivosDonanteService incentivosService,
                             SeguimientoService seguimientoService,
                             ResumenEntregasService resumenEntregasService,
                             DonacionesService donacionesService,
                             NotificacionesService notificacionesService,
                             @Value("${logisticas.ws.url:http://localhost:8083/ws-logistica}") String logisticaWsUrl) {
        this.incentivosService = incentivosService;
        this.seguimientoService = seguimientoService;
        this.resumenEntregasService = resumenEntregasService;
        this.donacionesService = donacionesService;
        this.logisticaWsUrl = logisticaWsUrl;
        this.notificacionesService = notificacionesService;
    }

    @ModelAttribute("rol")
    public String rol() {
        return "donante";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("titulo", "Dashboard · Donante");
        model.addAttribute("paginaActiva", "dashboard");
        Long idDonante = idDonante(model);
        if (idDonante == null) return "donante/dashboard";
        try {
            model.addAttribute("metricas", incentivosService.metricas(idDonante));
        } catch (ApiException | ServicioNoDisponibleException ignorada) {
        }
        try {
            model.addAttribute("resumen", resumenEntregasService.delDonante(idDonante));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        // Las últimas notificaciones reales del donante (si el servicio no responde, el resto del panel sigue andando)
        try {
            String mail = donacionesService.donante(idDonante).mail();
            model.addAttribute("notificaciones",
                notificacionesService.notificacionesDelUsuario(mail).stream().limit(3).toList());
        } catch (ApiException | ServicioNoDisponibleException ignorada) {
        }
        return "donante/dashboard";
    }

    @GetMapping("/mis-donaciones")
    public String misDonaciones(Model model) {
        model.addAttribute("titulo", "Mis Donaciones");
        model.addAttribute("paginaActiva", "mis-donaciones");
        Long idDonante = idDonante(model);
        if (idDonante == null) return "donante/mis-donaciones";
        try {
            List<DonacionDTO> donaciones = donacionesService.donacionesDelDonante(idDonante);
            model.addAttribute("donaciones", donaciones);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "donante/mis-donaciones";
    }

    @GetMapping("/entidades")
    public String entidades(Model model) {
        model.addAttribute("titulo", "Entidades Beneficiarias");
        model.addAttribute("paginaActiva", "entidades");
        try {
            List<EntidadBeneficiariaDTO> entidades = donacionesService.entidades();
            model.addAttribute("entidades", entidades);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "donante/entidades";
    }

    @GetMapping("/incentivos")
    public String incentivos(Model model) {
        model.addAttribute("titulo", "Incentivos");
        model.addAttribute("paginaActiva", "incentivos");
        Long idDonante = idDonante(model);
        if (idDonante == null) return "donante/incentivos";
        try {
            model.addAttribute("panel", incentivosService.obtenerPanel(idDonante));
        } catch (ApiException e) {
            model.addAttribute("errorServicio", e.getStatus() == 404
                ? "Todavía no estás registrado en el programa de incentivos. Se te da de alta con tu primera donación."
                : e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "donante/incentivos";
    }

    @PostMapping("/incentivos/insignias")
    public String cambiarVisibilidadInsignias(@RequestParam boolean visibles, Model model, RedirectAttributes redirectAttributes) {
        Long idDonante = idDonante(model);
        if (idDonante != null) {
            try {
                incentivosService.cambiarVisibilidadInsignias(idDonante, visibles);
                redirectAttributes.addFlashAttribute("mensaje", visibles
                    ? "Tus insignias ahora se muestran públicamente."
                    : "Tus insignias ya no se muestran públicamente.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            } catch (ApiException | ServicioNoDisponibleException e) {
                redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
                redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            }
        }
        return "redirect:/donante/incentivos";
    }

    @GetMapping("/perfil")
    public String perfil(Model model) {
        model.addAttribute("titulo", "Mi Perfil");
        model.addAttribute("paginaActiva", "perfil");
        Long idDonante = idDonante(model);
        if (idDonante == null) return "donante/perfil";
        try {
            DonanteDTO donante = donacionesService.donante(idDonante);
            model.addAttribute("donante", donante);
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        // Por separado: si incentivos no responde, los datos personales se muestran igual
        try {
            model.addAttribute("panelImpacto", incentivosService.panelImpacto(idDonante));
        } catch (ApiException e) {
            model.addAttribute("errorImpacto", e.getStatus() == 404
                ? "Todavía no estás registrado en el programa de incentivos. Tu impacto aparece con tu primera donación."
                : e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("errorImpacto", e.getMessage());
        }
        return "donante/perfil";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Model model) {
        model.addAttribute("titulo", "Notificaciones");
        model.addAttribute("paginaActiva", "notificaciones");
        Long idDonante = idDonante(model);
        if (idDonante == null) return "donante/notificaciones";
        try {
            String mail = donacionesService.donante(idDonante).mail();
            model.addAttribute("notificaciones", notificacionesService.notificacionesDelUsuario(mail));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "donante/notificaciones";
    }

    @GetMapping("/seguimiento")
    public String seguimiento(Model model) {
        model.addAttribute("titulo", "Seguimiento de Entregas");
        model.addAttribute("paginaActiva", "seguimiento");
        model.addAttribute("logisticaWsUrl", logisticaWsUrl);
        Long idDonante = idDonante(model);
        if (idDonante == null) return "donante/seguimiento";
        try {
            model.addAttribute("seguimientos", seguimientoService.entregasEnCaminoDelDonante(idDonante));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "donante/seguimiento";
    }

    private Long idDonante(Model model) {
        UsuarioActualDTO usuario = (UsuarioActualDTO) model.getAttribute("usuarioActual");
        Long id = usuario == null ? null : usuario.idDonante();
        model.addAttribute("sinVincular", id == null);
        return id;
    }
}