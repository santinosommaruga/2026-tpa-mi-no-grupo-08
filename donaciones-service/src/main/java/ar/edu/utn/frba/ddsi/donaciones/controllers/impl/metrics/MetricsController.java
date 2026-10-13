package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.metrics;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Controlador de Métricas públicas para la Landing Page (Backend: donaciones-service).
 * Mapeo base: /metricas
 *
 * Requisitos:
 * 1. Donaciones entregadas: cuenta las donaciones segmentadas cuyo estado actual sea ENTREGADA.
 * 2. Entidades beneficiarias: cuenta todas las entidades beneficiarias registradas.
 * 3. Donantes activos: cuenta todos los donantes registrados.
 * 4. Donaciones este mes: cuenta todas las donaciones registradas en el mes en curso.
 */
@RestController
@RequestMapping("/metricas")
@AllArgsConstructor
public class MetricsController {

    private final DonacionSegmentadaRepository donacionSegmentadaRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final DonanteRepository donanteRepository;
    private final DonacionRepository donacionRepository;

    /**
     * 1. Donaciones entregadas: cuenta las donaciones segmentadas cuyo estado actual es ENTREGADA
     */
    @GetMapping("/donaciones-entregadas")
    public Long countDonacionesEntregadas() {
        try {
            return (long) donacionSegmentadaRepository.findByEstado(TipoEstadoDonacion.ENTREGADA, null, null).size();
        } catch (Exception e) {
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
            return 0L;
        }
    }
}
