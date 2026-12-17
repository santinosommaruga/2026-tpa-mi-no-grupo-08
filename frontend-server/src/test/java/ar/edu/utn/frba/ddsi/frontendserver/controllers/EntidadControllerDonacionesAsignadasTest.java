package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.UsuarioActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.MiDonacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.NotificacionesService;
import ar.edu.utn.frba.ddsi.frontendserver.services.RecepcionService;
import ar.edu.utn.frba.ddsi.frontendserver.services.ResumenEntregasService;
import ar.edu.utn.frba.ddsi.frontendserver.services.SeguimientoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntidadControllerDonacionesAsignadasTest {

    @Mock
    private RecepcionService recepcionService;
    @Mock
    private SeguimientoService seguimientoService;
    @Mock
    private ResumenEntregasService resumenEntregasService;
    @Mock
    private DonacionesService donacionesService;
    @Mock
    private NotificacionesService notificacionesService;

    private EntidadController controller;

    @BeforeEach
    void setUp() {
        controller = new EntidadController(
                recepcionService,
                seguimientoService,
                resumenEntregasService,
                donacionesService,
                notificacionesService,
                "http://localhost:8083/ws-logistica");
    }

    @Test
    void muestraDonacionesAsignadasAunqueLogisticaAunNoHayaCreadoLaEntrega() {
        when(recepcionService.entregasDeLaEntidad(5L, null)).thenReturn(List.of());
        when(donacionesService.donacionesAsignadasAEntidad(5L)).thenReturn(List.of(donacion(11L)));
        ExtendedModelMap model = modeloDeEntidad();

        assertThat(controller.donacionesAsignadas(null, model)).isEqualTo("entidad/donaciones-asignadas");
        assertThat(model.getAttribute("donacionesSinEntrega")).isEqualTo(List.of(donacion(11L)));
        verify(donacionesService).donacionesAsignadasAEntidad(5L);
    }

    @Test
    void noDuplicaDonacionesQueYaTienenEntregaLogistica() {
        when(recepcionService.entregasDeLaEntidad(5L, null)).thenReturn(List.of(entrega(11L)));
        when(donacionesService.donacionesAsignadasAEntidad(5L)).thenReturn(List.of(donacion(11L), donacion(12L)));
        ExtendedModelMap model = modeloDeEntidad();

        controller.donacionesAsignadas(null, model);

        assertThat(model.getAttribute("donacionesSinEntrega")).isEqualTo(List.of(donacion(12L)));
        assertThat(model.getAttribute("entregas")).isEqualTo(List.of(entrega(11L)));
    }

    private ExtendedModelMap modeloDeEntidad() {
        ExtendedModelMap model = new ExtendedModelMap();
        model.addAttribute("usuarioActual", new UsuarioActualDTO("Entidad", "E", "ENTIDAD", null, 5L, null));
        return model;
    }

    private MiDonacionDTO donacion(Long id) {
        return new MiDonacionDTO(id, id, null, List.of(), null, null, "ASIGNADA",
                null, null, null, null, 5L, "Entidad");
    }

    private EntregaDTO entrega(Long idDonacion) {
        return new EntregaDTO("entrega-" + idDonacion, "ENT-" + idDonacion, "PENDIENTE",
                null, null, idDonacion, null, 5L, null, List.of(), null, null, null);
    }
}
