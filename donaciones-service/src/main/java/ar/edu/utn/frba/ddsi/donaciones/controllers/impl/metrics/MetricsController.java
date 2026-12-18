package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.metrics;

import ar.edu.utn.frba.ddsi.donaciones.dto.metrics.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Controlador de Métricas públicas para la Landing Page (Backend: donaciones-service).
 * Mapeo base: /metricas
 *
 * Requisitos:
 * 1. Donaciones entregadas: cuenta las donaciones segmentadas cuyo estado actual sea ENTREGADA.
 * 2. Entidades beneficiarias: cuenta todas las entidades beneficiarias registradas.
 * 3. Donantes activos: cuenta todos los donantes registrados.
 * 4. Donaciones este mes: cuenta todas las donaciones registradas en el mes en curso.
 * 5. Donaciones destacadas: 10 últimas donaciones segmentadas entregadas ordenadas por cantidad de item donación.
 */
@RestController
@RequestMapping("/metricas")
@AllArgsConstructor
@Transactional(readOnly = true)
public class MetricsController {

    private static final Logger log = LoggerFactory.getLogger(MetricsController.class);

    private final DonacionSegmentadaRepository donacionSegmentadaRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final DonanteRepository donanteRepository;
    private final DonacionRepository donacionRepository;
    private final PropuestaAsignacionRepository propuestaAsignacionRepository;

    /**
     * 1. Donaciones entregadas: cuenta las donaciones segmentadas cuyo estado actual es ENTREGADA
     */
    @GetMapping("/donaciones-entregadas")
    public Long countDonacionesEntregadas() {
        try {
            return (long) donacionSegmentadaRepository.findByEstado(TipoEstadoDonacion.ENTREGADA, null, null).size();
        } catch (Exception e) {
            log.error("Error al contar donaciones entregadas: {}", e.getMessage());
            return 0L;
        }
    }

    /**
     * 2. Entidades Beneficiarias: cuenta todas las entidades beneficiarias
     */
    @GetMapping("/entidades-count")
    public Long countEntidades() {
        try {
            return (long) entidadBeneficiariaRepository.findAll().size();
        } catch (Exception e) {
            log.error("Error al contar entidades beneficiarias: {}", e.getMessage());
            return 0L;
        }
    }

    /**
     * 3. Donantes activos: cuenta todos los donantes registrados
     */
    @GetMapping("/donantes-activos-count")
    public Long countDonantesActivos() {
        try {
            return (long) donanteRepository.findAll(null, null).size();
        } catch (Exception e) {
            log.error("Error al contar donantes activos: {}", e.getMessage());
            return 0L;
        }
    }

    /**
     * 4. Donaciones este mes: cuenta todas las donaciones registradas en el mes actual
     */
    @GetMapping("/donaciones-mes-actual")
    public Long countDonacionesMesActual() {
        try {
            LocalDate hoy = LocalDate.now();
            LocalDate inicioMes = hoy.withDayOfMonth(1);
            LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());
            return (long) donacionRepository.findAll(inicioMes, finMes).size();
        } catch (Exception e) {
            log.error("Error al contar donaciones del mes actual: {}", e.getMessage());
            return 0L;
        }
    }

    /**
     * 5. Donaciones destacadas del último mes:
     * Retorna las 10 últimas donaciones segmentadas cuyo estado sea ENTREGADA,
     * ordenadas por cantidad de item donación.
     */
    @GetMapping("/donaciones-destacadas")
    public List<DonacionDestacadaDTO> getDonacionesDestacadas(@RequestParam(name = "limite", defaultValue = "10") int limite) {
        // La landing usa las 10 de siempre; el mapa público pide más (máximo 100)
        int tope = Math.max(1, Math.min(limite, 100));
        try {
            LocalDate hoy = LocalDate.now();
            LocalDate inicioUltimoMes = hoy.minusDays(30);

            // 1. Buscar donaciones segmentadas entregadas en el último mes
            // MySQL devuelve como máximo 10, ya ordenadas: no se cargan todas las entregadas en memoria
            List<DonacionSegmentada> entregadas = donacionSegmentadaRepository.findDestacadas(
                TipoEstadoDonacion.ENTREGADA, inicioUltimoMes, tope);

            // Si no hay en los últimos 30 días (por ejemplo en ambiente local de pruebas), buscar todas las entregadas
            if (entregadas == null || entregadas.isEmpty()) {
                entregadas = donacionSegmentadaRepository.findDestacadas(TipoEstadoDonacion.ENTREGADA, null, tope);
            }

            if (entregadas == null || entregadas.isEmpty()) {
                return List.of();
            }

            // 2. Mapear a DTO con los campos solicitados del dominio, ordenar por cantidad descendente y limitar a 10
            return entregadas.stream()
                .map(this::toDestacadaDTO)
                .sorted(Comparator.comparing(DonacionDestacadaDTO::cantidad, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(DonacionDestacadaDTO::fechaDonacion, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(tope)
                .toList();

        } catch (Exception e) {
            log.error("Error obteniendo donaciones destacadas del último mes: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * Mapeo de la entidad DonacionSegmentada al DTO público de Donación Destacada:
     * - Categoria: DonacionSegmentada.Subcategoria.Categoria.nombre
     * - Descripcion del bien: DonacionSegmentada.ItemDonacion.Bien.descripcion (o nombre de subcategoría si no tiene ítem)
     * - Fecha: DonacionSegmentada.Donacion.fechaRegistro
     * - Cantidad: DonacionSegmentada.ItemDonacion.Cantidad (o DonacionSegmentada.cantidad)
     * - Unidad: DonacionSegmentada.unidad.name
     * - Entidad: "Acá va el nombre de la Entidad Beneficiaria"
     * - Foto: DonacionSegmentada.ItemDonacion.path_foto
     */
    private DonacionDestacadaDTO toDestacadaDTO(DonacionSegmentada ds) {
        // Categoria: DonacionSegmentada.Subcategoria.Categoria.nombre
        String categoria = "General";
        if (ds.getSubcategoria() != null && ds.getSubcategoria().getCategoria() != null) {
            categoria = ds.getSubcategoria().getCategoria().getNombre();
        }

        // Descripcion del bien, cantidad y foto desde DonacionSegmentada.ItemDonacion
        String descripcionBien = "Donación de bienes";
        Double cantidad = ds.getCantidad() != null ? ds.getCantidad() : 1.0;
        String pathFoto = null;

        if (ds.getItemsADonar() != null && !ds.getItemsADonar().isEmpty()) {
            ItemDonacion primerItem = ds.getItemsADonar().get(0);
            if (primerItem != null) {
                if (primerItem.getBien() != null && primerItem.getBien().getDescripcion() != null) {
                    descripcionBien = primerItem.getBien().getDescripcion();
                }
                if (primerItem.getCantidad() != null) {
                    cantidad = primerItem.getCantidad();
                }
                if (primerItem.getPath_foto() != null && !primerItem.getPath_foto().isBlank()) {
                    pathFoto = primerItem.getPath_foto();
                }
            }
        } else if (ds.getSubcategoria() != null && ds.getSubcategoria().getNombre() != null) {
            // Fallback seguro si la donación segmentada no tiene ítems asociados
            descripcionBien = ds.getSubcategoria().getNombre();
        }

        // Fecha: DonacionSegmentada.Donacion.fechaRegistro
        LocalDate fechaDonacion = LocalDate.now();
        if (ds.getDonacion() != null && ds.getDonacion().getFechaRegistro() != null) {
            fechaDonacion = ds.getDonacion().getFechaRegistro();
        } else if (ds.getFechaRegistro() != null) {
            fechaDonacion = ds.getFechaRegistro();
        }

        // Unidad: DonacionSegmentada.unidad.name
        String unidad = ds.getUnidad() != null ? ds.getUnidad().name() : "UNIDADES";

        // Entidad Beneficiaria: sale de la propuesta de asignación aceptada para esta donación
        String entidadBeneficiaria = "Entidad beneficiaria";
        PropuestaAsignacion propuesta = propuestaAsignacionRepository.findByDonacionAsignada(ds.getId());
        if (propuesta != null && propuesta.getNecesidad() != null
            && propuesta.getNecesidad().getSolicitud() != null
            && propuesta.getNecesidad().getSolicitud().getEntidadSolicitante() != null
            && propuesta.getNecesidad().getSolicitud().getEntidadSolicitante().getRazonSocial() != null) {
            entidadBeneficiaria = propuesta.getNecesidad().getSolicitud().getEntidadSolicitante().getRazonSocial();
        }
        return new DonacionDestacadaDTO(
                ds.getId(),
                categoria,
                descripcionBien,
                fechaDonacion,
                cantidad,
                unidad,
                entidadBeneficiaria,
                pathFoto
        );
    }
}

