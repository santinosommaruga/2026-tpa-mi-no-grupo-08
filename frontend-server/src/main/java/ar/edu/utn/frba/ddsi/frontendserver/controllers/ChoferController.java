package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.HojaDeRutaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.frontendserver.services.HojaDeRutaService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/chofer")
public class ChoferController {
    private final HojaDeRutaService hojaDeRutaService;

    public ChoferController(HojaDeRutaService hojaDeRutaService) {
        this.hojaDeRutaService = hojaDeRutaService;
    }

    @ModelAttribute("rol")
    public String rol() {
        return "chofer";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "redirect:/chofer/ruta";
    }

    @GetMapping("/ruta")
    public String ruta(Model model) {
        model.addAttribute("titulo", "Mi Hoja de Ruta");
        model.addAttribute("paginaActiva", "ruta");
        Long idChofer = idChofer(model);
        if (idChofer == null) {
            return "chofer/ruta";
        }
        try {
            hojaDeRutaService.delChofer(idChofer).ifPresent(hoja -> model.addAttribute("hoja", hoja));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "chofer/ruta";
    }

    @PostMapping("/ruta/iniciar")
    public String iniciarRecorrido(Model model, RedirectAttributes redirectAttributes) {
        Long idChofer = idChofer(model);
        if (idChofer == null) {
            return "redirect:/chofer/ruta";
        }
        try {
            HojaDeRutaDTO hoja = hojaDeRutaService.iniciarRecorrido(idChofer);
            redirectAttributes.addFlashAttribute("mensaje", "Recorrido iniciado. Las entregas del camión "
                    + hoja.patenteCamion() + " pasaron a «En traslado».");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/chofer/ruta";
    }

    @PostMapping("/ubicacion")
    public ResponseEntity<String> informarUbicacion(@RequestParam double latitud, @RequestParam double longitud, Model model) {
        Long idChofer = idChofer(model);
        if (idChofer == null) {
            return ResponseEntity.status(403).body("Tu usuario no está vinculado a un chofer");
        }
        try {
            hojaDeRutaService.informarUbicacion(idChofer, latitud, longitud);
            return ResponseEntity.noContent().build();
        } catch (ApiException e) {
            return ResponseEntity.status(e.getStatus()).body(e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            return ResponseEntity.status(503).body(e.getMessage());
        }
    }

    // Flujo de error 3: el chofer está en el destino y la entrega no se pudo concretar
    @PostMapping("/ruta/entregas/fallida")
    public String registrarEntregaFallida(@RequestParam String idEntrega, @RequestParam(required = false) String motivo,
                                          Model model, RedirectAttributes redirectAttributes) {
        Long idChofer = idChofer(model);
        if (idChofer == null) {
            return "redirect:/chofer/ruta";
        }
        try {
            hojaDeRutaService.registrarEntregaFallida(idChofer, idEntrega, motivo);
            redirectAttributes.addFlashAttribute("mensaje", "Registramos que la entrega no se pudo concretar. Se avisó a la entidad, al donante y a la administración; la donación vuelve con vos al depósito.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/chofer/ruta";
    }

    private Long idChofer(Model model) {
        UsuarioActualDTO usuario = (UsuarioActualDTO) model.getAttribute("usuarioActual");
        Long id = usuario == null ? null : usuario.idRepartidor();
        model.addAttribute("sinVincular", id == null);
        return id;
    }
}