package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionPendienteAsignacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionSegmentadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.PropuestaAsignacionResponseDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.PropuestasDashboardResponseDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.SubcategoriaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MesRankingDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionVistaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RutaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.FlotaService;
import ar.edu.utn.frba.ddsi.frontendserver.services.NotificacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.RankingService;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.OpcionDonanteDTO;
import org.springframework.security.core.Authentication;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final FlotaService flotaService;
    private final RankingService rankingService;
    private final DonacionesService donacionesService;
    private final NotificacionesService notificacionesService;

    public AdminController(FlotaService flotaService, RankingService rankingService,
                           DonacionesService donacionesService, NotificacionesService notificacionesService) {
        this.flotaService = flotaService;
        this.rankingService = rankingService;
        this.donacionesService = donacionesService;
        this.notificacionesService = notificacionesService;
    }

    // Las notificaciones que recibió el administrador logueado: se buscan por su mail, igual que en donante y entidad
    @GetMapping("/notificaciones")
    public String notificaciones(Model model, Authentication authentication) {
        model.addAttribute("titulo", "Notificaciones");
        model.addAttribute("paginaActiva", "notificaciones");
        try {
            model.addAttribute("notificaciones", notificacionesService.notificacionesDelUsuario(authentication.getName()));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "admin/notificaciones";
    }

    @ModelAttribute("rol")
    public String rol() {
        return "admin";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("titulo", "Dashboard · Administración");
        model.addAttribute("paginaActiva", "dashboard");
        try {
            model.addAttribute("resumen", flotaService.obtenerResumen());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorLogistica", e.getMessage());
        }
        try {
            model.addAttribute("podio", rankingService.ultimoPodio());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorIncentivos", e.getMessage());
        }
        return "admin/dashboard";
    }

    @GetMapping("/registrar-donacion")
    public String registrarDonacion(Model model) {
        model.addAttribute("titulo", "Registro de Donantes y Donaciones");
        model.addAttribute("paginaActiva", "registrar-donacion");
        if (!model.containsAttribute("donanteForm")) {
            model.addAttribute("donanteForm", new DonanteForm());
        }
        if (!model.containsAttribute("donacionForm")) {
            model.addAttribute("donacionForm", new DonacionForm());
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
            model.addAttribute("bienesCatalogo", donacionesService.bienes());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("bienesCatalogo", List.of());
            model.addAttribute("errorBienes", e.getMessage());
        }
        // Si la pantalla vuelve por un error al registrar, mostramos el donante que ya se había elegido
        DonacionForm donacionForm = (DonacionForm) model.getAttribute("donacionForm");
        if (donacionForm != null && donacionForm.getIdDonante() != null) {
            try {
                model.addAttribute("donanteSeleccionado",
                        OpcionDonanteDTO.de(donacionesService.donante(donacionForm.getIdDonante())).texto());
            } catch (ApiException | ServicioNoDisponibleException e) {
                // Sin nombre: el admin lo vuelve a buscar
            }
        }
        return "admin/registrar-donacion";
    }


    // La usa el buscador de "Registrar donación" (JavaScript): devuelve datos en JSON, no una pantalla
    @GetMapping("/donantes/buscar")
    @ResponseBody
    public ResponseEntity<List<OpcionDonanteDTO>> buscarDonantes(@RequestParam String texto) {
        String buscado = texto.trim();
        if (buscado.length() < 3) {
            return ResponseEntity.ok(List.of());
        }
        try {
            List<OpcionDonanteDTO> opciones = donacionesService.buscarDonantes(buscado).stream()
                    .map(OpcionDonanteDTO::de)
                    .toList();
            return ResponseEntity.ok(opciones);
        } catch (ApiException | ServicioNoDisponibleException e) {
            // 503: la pantalla muestra "no se pudo buscar" en vez de "no hay resultados"
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    @PostMapping("/donantes")
    public String registrarDonante(@ModelAttribute("donanteForm") DonanteForm form,
                                   RedirectAttributes redirectAttributes) {
        try {
            var donante = donacionesService.registrarDonanteDesdeAdministracion(form);
            redirectAttributes.addFlashAttribute("mensaje",
                "Donante registrado correctamente (ID: " + donante.idDonante() + ").");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            redirectAttributes.addFlashAttribute("donanteForm", form);
            redirectAttributes.addFlashAttribute("tabActiva", "donante");
        }
        return "redirect:/admin/registrar-donacion";
    }

    @PostMapping("/donaciones")
    public String registrarDonacion(@ModelAttribute("donacionForm") DonacionForm form,
                                    RedirectAttributes redirectAttributes) {
        try {
            donacionesService.registrarDonacion(form);
            redirectAttributes.addFlashAttribute("mensaje", "Donación registrada correctamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/admin/deposito";
        } catch (ApiException | ServicioNoDisponibleException | ValidationException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            redirectAttributes.addFlashAttribute("donacionForm", form);
            redirectAttributes.addFlashAttribute("tabActiva", "donacion");
        }
        return "redirect:/admin/registrar-donacion";
    }

    @GetMapping("/deposito")
    public String deposito(@RequestParam(name = "categoriaId", required = false) Long categoriaId,
                           @RequestParam(name = "subcategoriaId", required = false) Long subcategoriaId,
                           @RequestParam(name = "vencimientoDesde", required = false) LocalDate vencimientoDesde,
                           @RequestParam(name = "vencimientoHasta", required = false) LocalDate vencimientoHasta,
                           @RequestParam(name = "donante", required = false) String donante,
                           Model model) {
        model.addAttribute("titulo", "Donaciones en Depósito");
        model.addAttribute("paginaActiva", "deposito");
        model.addAttribute("donacionesSegmentadas", List.of());
        model.addAttribute("donantesPorId", Map.of());
        model.addAttribute("subcategoriasPorId", Map.of());
        model.addAttribute("categoriasDeposito", List.of());
        model.addAttribute("subcategoriasDeposito", List.of());
        model.addAttribute("totalDonaciones", 0);
        model.addAttribute("categoriaSeleccionada", categoriaId);
        model.addAttribute("subcategoriaSeleccionada", subcategoriaId);
        model.addAttribute("vencimientoDesde", vencimientoDesde);
        model.addAttribute("vencimientoHasta", vencimientoHasta);
        model.addAttribute("donanteBuscado", donante);
        try {
            List<DonacionSegmentadaDTO> todasLasDonaciones = donacionesService.donacionesEnDeposito();
            // Solo los donantes que tienen donaciones en el depósito, no los miles registrados
            List<Long> idsDonantes = todasLasDonaciones.stream()
                .map(DonacionSegmentadaDTO::idDonante)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            List<DonanteDTO> donantes = donacionesService.donantesPorIds(idsDonantes);
            List<SubcategoriaDTO> subcategorias = donacionesService.todasLasSubcategorias();
            Map<Long, DonanteDTO> donantesPorId = donantes.stream().collect(
                Collectors.toMap(DonanteDTO::idDonante, Function.identity()));
            Map<Long, SubcategoriaDTO> subcategoriasPorId = subcategorias.stream().collect(
                Collectors.toMap(SubcategoriaDTO::idSubcategoria, Function.identity()));
            List<CategoriaDTO> categorias = subcategorias.stream()
                .map(SubcategoriaDTO::categoriaResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(CategoriaDTO::idCategoria, Function.identity(), (primera, ignorada) -> primera))
                .values().stream()
                .sorted(Comparator.comparing(CategoriaDTO::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();

            String busquedaDonante = donante == null ? "" : donante.trim().toLowerCase(Locale.ROOT);
            String busquedaDocumento = donante == null ? "" : donante.replaceAll("\\D", "");
            List<DonacionSegmentadaDTO> donacionesFiltradas = todasLasDonaciones.stream()
                .filter(donacion -> {
                    SubcategoriaDTO subcategoria = subcategoriasPorId.get(donacion.idSubcategoria());
                    DonanteDTO donanteDTO = donantesPorId.get(donacion.idDonante());
                    boolean coincideCategoria = categoriaId == null || (subcategoria != null
                        && subcategoria.categoriaResponse() != null
                        && Objects.equals(categoriaId, subcategoria.categoriaResponse().idCategoria()));
                    boolean coincideSubcategoria = subcategoriaId == null
                        || Objects.equals(subcategoriaId, donacion.idSubcategoria());
                    boolean coincideDonante = busquedaDonante.isEmpty() || (donanteDTO != null
                        && ((donanteDTO.nombreORazonSocial() != null
                            && donanteDTO.nombreORazonSocial().toLowerCase(Locale.ROOT).contains(busquedaDonante))
                            || (!busquedaDocumento.isEmpty() && donanteDTO.numeroDocumentoOCuil() != null
                            && donanteDTO.numeroDocumentoOCuil().toString().contains(busquedaDocumento))));
                    boolean coincideVencimiento = donacion.itemsADonar() != null && donacion.itemsADonar().stream()
                        .anyMatch(item -> item.fechaVencimiento() != null
                            && (vencimientoDesde == null || !item.fechaVencimiento().isBefore(vencimientoDesde))
                            && (vencimientoHasta == null || !item.fechaVencimiento().isAfter(vencimientoHasta)));
                    boolean sinFiltroVencimiento = vencimientoDesde == null && vencimientoHasta == null;
                    return coincideCategoria && coincideSubcategoria && coincideDonante
                        && (sinFiltroVencimiento || coincideVencimiento);
                })
                .toList();

            model.addAttribute("donacionesSegmentadas", donacionesFiltradas);
            model.addAttribute("donantesPorId", donantesPorId);
            model.addAttribute("subcategoriasPorId", subcategoriasPorId);
            model.addAttribute("categoriasDeposito", categorias);
            model.addAttribute("subcategoriasDeposito", subcategorias);
            model.addAttribute("totalDonaciones", donacionesFiltradas.size());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "admin/deposito";
    }

    @PostMapping("/deposito/{idDonacionSegmentada}/vencida")
    public String marcarDonacionVencida(@PathVariable Long idDonacionSegmentada,
                                        @RequestParam(name = "categoriaId", required = false) Long categoriaId,
                                        @RequestParam(name = "subcategoriaId", required = false) Long subcategoriaId,
                                        @RequestParam(name = "vencimientoDesde", required = false) LocalDate vencimientoDesde,
                                        @RequestParam(name = "vencimientoHasta", required = false) LocalDate vencimientoHasta,
                                        @RequestParam(name = "donante", required = false) String donante,
                                        RedirectAttributes redirectAttributes) {
        try {
            donacionesService.marcarDonacionVencida(idDonacionSegmentada);
            redirectAttributes.addFlashAttribute("mensaje",
                "La donación #" + idDonacionSegmentada + " se marcó como vencida.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        redirectAttributes.addAttribute("categoriaId", categoriaId);
        redirectAttributes.addAttribute("subcategoriaId", subcategoriaId);
        redirectAttributes.addAttribute("vencimientoDesde", vencimientoDesde);
        redirectAttributes.addAttribute("vencimientoHasta", vencimientoHasta);
        redirectAttributes.addAttribute("donante", donante);
        return "redirect:/admin/deposito";
    }

    @GetMapping("/asignacion")
    public String asignacion(@RequestParam(defaultValue = "0") int indice,
                             Model model) {
        model.addAttribute("titulo", "Asignación de Donaciones");
        model.addAttribute("paginaActiva", "asignacion");
        try {
            // Se pide de a una donación por vez (una "página" de tamaño 1): el servidor devuelve solo esa
            // donación y el total, en lugar de todas las pendientes
            PropuestasDashboardResponseDTO dashboard =
                donacionesService.donacionesPendientesAsignacion(Math.max(0, indice), 1);
            List<DonacionPendienteAsignacionDTO> pendientes =
                (dashboard != null && dashboard.donacionesPendientes() != null)
                    ? dashboard.donacionesPendientes()
                    : List.of();
            long totalPendientes = dashboard != null ? dashboard.totalDonacionesPendientes() : 0;

            model.addAttribute("totalPendientes", totalPendientes);

            if (!pendientes.isEmpty()) {
                DonacionPendienteAsignacionDTO donacionActual = pendientes.get(0);
                model.addAttribute("donacionActual", donacionActual);
                model.addAttribute("indiceActual", dashboard.pagina());
                model.addAttribute("propuestaSeleccionada", primeraPropuesta(donacionActual));
            }
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
            model.addAttribute("totalPendientes", 0);
        }
        return "admin/asignacion";
    }

    @PostMapping("/asignacion/generar")
    public String generarAsignacion(@RequestParam(defaultValue = "0") int indice,
                                    RedirectAttributes redirectAttributes) {
        try {
            PropuestasDashboardResponseDTO resultado = donacionesService.generarAsignacion();
            long cantidadPropuestas = contarPropuestas(resultado);
            if (cantidadPropuestas == 0) {
                redirectAttributes.addFlashAttribute("mensaje",
                    "Matchmaking ejecutado, pero no se encontraron propuestas. Verificá que haya donaciones EN_DEPOSITO y necesidades NO_CUBIERTA o PARCIALMENTE_CUBIERTA de la misma subcategoría.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "info");
            } else {
                redirectAttributes.addFlashAttribute("mensaje",
                    "Matchmaking ejecutado correctamente. Se generaron " + cantidadPropuestas + " propuestas.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            }
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/admin/asignacion?indice=" + Math.max(0, indice);
    }

    private long contarPropuestas(PropuestasDashboardResponseDTO resultado) {
        if (resultado == null || resultado.donacionesPendientes() == null) {
            return 0;
        }
        return resultado.donacionesPendientes().stream()
            .filter(donacion -> donacion.porAlgoritmo() != null)
            .flatMap(donacion -> donacion.porAlgoritmo().values().stream())
            .filter(propuestas -> propuestas != null)
            .mapToLong(List::size)
            .sum();
    }

    @PostMapping("/asignacion/confirmar")
    public String confirmarAsignacion(@RequestParam Long idPropuesta,
                                      RedirectAttributes redirectAttributes) {
        try {
            donacionesService.confirmarAsignacion(idPropuesta);
            redirectAttributes.addFlashAttribute("mensaje",
                "Asignación confirmada correctamente. Se notificó al donante y a la entidad beneficiaria.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/admin/asignacion";
    }

    private PropuestaAsignacionResponseDTO primeraPropuesta(DonacionPendienteAsignacionDTO donacion) {
        if (donacion.coincidencias() != null && !donacion.coincidencias().isEmpty()) {
            return donacion.coincidencias().get(0);
        }
        if (donacion.porAlgoritmo() != null) {
            for (List<PropuestaAsignacionResponseDTO> lista : donacion.porAlgoritmo().values()) {
                if (lista != null && !lista.isEmpty()) {
                    return lista.get(0);
                }
            }
        }
        return null;
    }

    @GetMapping("/camiones")
    public String camiones(Model model) {
        model.addAttribute("camionNuevo", new CamionForm());
        model.addAttribute("camionEditado", new CamionForm());
        return vistaCamiones(model);
    }

    @PostMapping("/camiones/crear")
    public String crearCamion(@ModelAttribute("camionNuevo") CamionForm form,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            CamionDTO creado = flotaService.crearCamion(form);
            redirectAttributes.addFlashAttribute("mensaje", "Camión " + creado.patente() + " agregado a la flota.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/admin/camiones";
        } catch (ValidationException e) {
            convertirValidationExceptionABindingResult(e, bindingResult, model);
        } catch (ApiException | ServicioNoDisponibleException e) {
            mostrarError(model, e.getMessage());
        }
        model.addAttribute("camionEditado", new CamionForm());
        model.addAttribute("modalAbierto", "alta");
        return vistaCamiones(model);
    }

    @PostMapping("/camiones/actualizar")
    public String actualizarCamion(@ModelAttribute("camionEditado") CamionForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        try {
            CamionDTO actualizado = flotaService.actualizarCamion(form);
            redirectAttributes.addFlashAttribute("mensaje", "Datos del camión " + actualizado.patente() + " actualizados.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/admin/camiones";
        } catch (ValidationException e) {
            convertirValidationExceptionABindingResult(e, bindingResult, model);
        } catch (ApiException | ServicioNoDisponibleException e) {
            mostrarError(model, e.getMessage());
        }
        model.addAttribute("camionNuevo", new CamionForm());
        model.addAttribute("modalAbierto", "edicion");
        return vistaCamiones(model);
    }

    @PostMapping("/camiones/{id}/eliminar")
    public String eliminarCamion(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            flotaService.eliminarCamion(id);
            redirectAttributes.addFlashAttribute("mensaje", "Camión eliminado de la flota.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/admin/camiones";
    }

    // Flujo de error 3: la admin confirma que la donación de una entrega fallida volvió al depósito
    @PostMapping("/entregas/{id}/vuelta-deposito")
    public String vueltaDeposito(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            flotaService.registrarVueltaDeposito(id);
            redirectAttributes.addFlashAttribute("mensaje", "La donación volvió al depósito. La entrega quedó pendiente y se va a replanificar.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/admin/camiones";
    }

    @PostMapping("/camiones/planificar")
    public String planificarEntregas(RedirectAttributes redirectAttributes) {
        try {
            int entregas = flotaService.planificarPendientes();
            if (entregas == 0) {
                redirectAttributes.addFlashAttribute("mensaje", "No hay entregas pendientes sin ruta para planificar.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "info");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "Se mandaron " + entregas + (entregas == 1 ? " entrega" : " entregas")
                    + " al planificador externo. La ruta aparece acá en menos de un minuto.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            }
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/admin/camiones";
    }

    private static final int CAMIONES_POR_PAGINA = 6;

    private String vistaCamiones(Model model) {
        model.addAttribute("titulo", "Administración de Entregas");
        model.addAttribute("paginaActiva", "camiones");
        try {
            List<RutaDTO> rutas = flotaService.obtenerRutas();
            List<CamionVistaDTO> flota = flotaService.obtenerFlota(rutas);
            model.addAttribute("flota", flota);
            model.addAttribute("flotaPaginas", flotaService.enPaginas(flota, CAMIONES_POR_PAGINA));
            model.addAttribute("rutasEnCurso", flotaService.rutasEnCurso(rutas));
            model.addAttribute("entregasPendientes", flotaService.obtenerEntregasPendientes());
            model.addAttribute("entregasFallidas", flotaService.obtenerEntregasFallidas());
            model.addAttribute("planificacionesEnCurso", flotaService.planificacionesEnCurso());
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
            model.addAttribute("flota", List.of());
            model.addAttribute("rutasEnCurso", List.of());
            model.addAttribute("entregasPendientes", List.of());
            model.addAttribute("entregasFallidas", List.of());
        }
        return "admin/camiones";
    }

    @GetMapping("/ranking")
    public String ranking(@RequestParam(required = false) String mes, Model model) {
        model.addAttribute("titulo", "Ranking de Donantes");
        model.addAttribute("paginaActiva", "ranking");
        model.addAttribute("mesEnCurso", rankingService.mesEnCurso());
        try {
            List<MesRankingDTO> meses = rankingService.mesesConRanking();
            model.addAttribute("meses", meses);
            if (meses.isEmpty()) {
                return "admin/ranking";
            }
            String pedido = rankingService.normalizarMes(mes);
            MesRankingDTO seleccionado = meses.stream()
                .filter(m -> m.clave().equals(pedido))
                .findFirst()
                .orElse(meses.get(0));
            if (mes != null && !seleccionado.clave().equals(pedido)) {
                model.addAttribute("mensaje", "No hay ranking para ese mes; se muestra el más reciente.");
                model.addAttribute("tipoMensaje", "info");
            }
            model.addAttribute("mesSeleccionado", seleccionado);
            model.addAttribute("ranking", rankingService.ranking(seleccionado.clave()));
            model.addAttribute("historial", rankingService.historial(meses, seleccionado.clave()));
        } catch (ApiException | ServicioNoDisponibleException e) {
            model.addAttribute("errorServicio", e.getMessage());
        }
        return "admin/ranking";
    }

    // Calcula el ranking en el momento (el programado corre al cierre de cada mes) y muestra ese mes
    @PostMapping("/ranking/calcular")
    public String calcularRanking(@RequestParam(required = false) String mes, RedirectAttributes redirectAttributes) {
        try {
            MesRankingDTO calculado = rankingService.calcular(mes);
            redirectAttributes.addFlashAttribute("mensaje", "Se calculó el ranking de " + calculado.etiqueta() + ".");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/admin/ranking?mes=" + calculado.clave();
        } catch (ApiException | ServicioNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/admin/ranking";
        }
    }

    @GetMapping("/importar-csv")
    public String importarCsv(Model model) {
        model.addAttribute("titulo", "Importar Donantes (CSV)");
        model.addAttribute("paginaActiva", "importar-csv");
        return "admin/importar-csv";
    }

    private void convertirValidationExceptionABindingResult(ValidationException e, BindingResult bindingResult, Model model) {
        if (e.hasFieldErrors()) {
            e.getFieldErrors().forEach((campo, error) -> {
                if (!bindingResult.hasFieldErrors(campo)) {
                    bindingResult.rejectValue(campo, "error." + campo, error);
                }
            });
        } else {
            mostrarError(model, e.getMessage());
        }
    }

    private void mostrarError(Model model, String mensaje) {
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("tipoMensaje", "danger");
    }
}