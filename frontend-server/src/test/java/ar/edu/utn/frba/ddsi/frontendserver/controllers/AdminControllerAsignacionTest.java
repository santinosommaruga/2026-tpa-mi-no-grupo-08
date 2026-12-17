package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionPendienteAsignacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.PropuestaAsignacionResponseDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.PropuestasDashboardResponseDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.NotificacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.FlotaService;
import ar.edu.utn.frba.ddsi.frontendserver.services.RankingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllerAsignacionTest {

    @Mock
    private FlotaService flotaService;
    @Mock
    private RankingService rankingService;
    @Mock
    private DonacionesService donacionesService;
    @Mock
    private NotificacionesService notificacionesService;

    private AdminController controller;

    @BeforeEach
    void setUp() {
        controller = new AdminController(flotaService, rankingService, donacionesService, notificacionesService);
    }

    @Test
    void asignacionMuestraDonacionPendienteDeAUnaYSeleccionaPorIndiceOId() {
        PropuestaAsignacionResponseDTO p1 = new PropuestaAsignacionResponseDTO(
            10L, 1L, 50L, "Fideos secos", 100, "UNIDADES", "RECURRENTE", "SEMANAL",
            5L, "Comedor Sonrisas", "Escobar", "11223344", 0.95, "COMPATIBILIDAD_SEMANTICA", true
        );
        DonacionPendienteAsignacionDTO d1 = new DonacionPendienteAsignacionDTO(
            1L, 100L, "EN_DEPOSITO", LocalDate.of(2026, 4, 5),
            "Alimentos", "Fideos secos", 100.0, "UNIDADES", null, "Fideos secos",
            "Pastas del Sur", "JURIDICO", List.of(p1), Map.of("COMPATIBILIDAD_SEMANTICA", List.of(p1))
        );
        DonacionPendienteAsignacionDTO d2 = new DonacionPendienteAsignacionDTO(
            2L, 101L, "EN_DEPOSITO", LocalDate.of(2026, 4, 6),
            "Indumentaria", "Camperas", 10.0, "UNIDADES", null, "Camperas",
            "Juan Pérez", "HUMANO", List.of(), Map.of()
        );

        when(donacionesService.donacionesPendientesAsignacion())
            .thenReturn(new PropuestasDashboardResponseDTO(List.of(d1, d2)));

        ExtendedModelMap modelPorIndice = new ExtendedModelMap();
        String vista = controller.asignacion(null, 1, modelPorIndice);

        assertThat(vista).isEqualTo("admin/asignacion");
        assertThat(modelPorIndice.getAttribute("totalPendientes")).isEqualTo(2);
        assertThat(modelPorIndice.getAttribute("indiceActual")).isEqualTo(1);
        assertThat(modelPorIndice.getAttribute("donacionActual")).isEqualTo(d2);
        assertThat(modelPorIndice.getAttribute("propuestaSeleccionada")).isNull();

        ExtendedModelMap modelPorId = new ExtendedModelMap();
        controller.asignacion(1L, 0, modelPorId);

        assertThat(modelPorId.getAttribute("indiceActual")).isEqualTo(0);
        assertThat(modelPorId.getAttribute("donacionActual")).isEqualTo(d1);
        assertThat(modelPorId.getAttribute("propuestaSeleccionada")).isEqualTo(p1);
    }

    @Test
    void confirmarAsignacionInvocaServicioYRedirige() {
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.confirmarAsignacion(10L, redirect);

        verify(donacionesService).confirmarAsignacion(10L);
        assertThat(view).isEqualTo("redirect:/admin/asignacion");
        assertThat(redirect.getFlashAttributes().get("tipoMensaje")).isEqualTo("success");
    }

    @Test
    void generarAsignacionInformaCuandoNoSeGeneraronPropuestas() {
        when(donacionesService.generarAsignacion())
            .thenReturn(new PropuestasDashboardResponseDTO(List.of()));
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.generarAsignacion(null, redirect);

        assertThat(view).isEqualTo("redirect:/admin/asignacion");
        assertThat(redirect.getFlashAttributes().get("tipoMensaje")).isEqualTo("info");
        assertThat(redirect.getFlashAttributes().get("mensaje").toString())
            .contains("no se encontraron propuestas");
    }

    @Test
    void generarAsignacionInformaLaCantidadDePropuestasCreadas() {
        PropuestaAsignacionResponseDTO propuesta = new PropuestaAsignacionResponseDTO(
            10L, 1L, 50L, "Fideos secos", 100, "UNIDADES", "RECURRENTE", "SEMANAL",
            5L, "Comedor Sonrisas", "Escobar", "11223344", 0.95, "COMPATIBILIDAD_SEMANTICA", true
        );
        DonacionPendienteAsignacionDTO donacion = new DonacionPendienteAsignacionDTO(
            1L, 100L, "EN_DEPOSITO", LocalDate.of(2026, 4, 5),
            "Alimentos", "Fideos secos", 100.0, "UNIDADES", null, "Fideos secos",
            "Pastas del Sur", "JURIDICO", List.of(propuesta), Map.of("COMPATIBILIDAD_SEMANTICA", List.of(propuesta))
        );
        when(donacionesService.generarAsignacion())
            .thenReturn(new PropuestasDashboardResponseDTO(List.of(donacion)));
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        controller.generarAsignacion(null, redirect);

        assertThat(redirect.getFlashAttributes().get("tipoMensaje")).isEqualTo("success");
        assertThat(redirect.getFlashAttributes().get("mensaje").toString())
            .contains("Se generaron 1 propuestas");
    }
}
