package ar.edu.utn.frba.ddsi.logisticas;

import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.Services.impl.ChoferServiceImpl;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.ReportanteNoEntrega;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Flujo de error 3: entrega no satisfactoria en el destino logístico
class EntregaFallidaTests {

    private CamionRepository camionRepository;
    private RutaRepository rutaRepository;
    private EntregaRepository entregaRepository;
    private EntregaService entregaService;
    private ChoferServiceImpl choferService;
    private Ruta ruta;

    @BeforeEach
    void setUp() {
        camionRepository = mock(CamionRepository.class);
        rutaRepository = mock(RutaRepository.class);
        entregaRepository = mock(EntregaRepository.class);
        entregaService = mock(EntregaService.class);
        choferService = new ChoferServiceImpl(camionRepository, rutaRepository, entregaRepository, entregaService, -34.6, -58.4);

        Camion camion = new Camion();
        camion.setPatente("AB123CD");
        ruta = new Ruta();
        ruta.setId("ruta-1");
        ruta.setPatenteCamion("AB123CD");
        ruta.setEstado(EstadoRuta.EN_CURSO);
        when(camionRepository.findByIdChofer(900L)).thenReturn(camion);
        when(rutaRepository.findActualPorPatente("AB123CD")).thenReturn(Optional.of(ruta));
    }

    private Entrega entregaEnTraslado(String rutaId) {
        Entrega entrega = new Entrega();
        entrega.setId("ent-1");
        entrega.setRutaId(rutaId);
        entrega.setEstadoEntrega(EstadoEntrega.EN_TRASLADO);
        return entrega;
    }

    @Test
    void marcarNoRecibidaRegistraMotivoFechaYQuienInformo() {
        Entrega entrega = entregaEnTraslado("ruta-1");

        entrega.marcarNoRecibida("La entidad estaba cerrada", ReportanteNoEntrega.CHOFER);

        assertEquals(EstadoEntrega.NO_RECIBIDA, entrega.getEstadoEntrega());
        assertEquals("La entidad estaba cerrada", entrega.getMotivoNoEntrega());
        assertNotNull(entrega.getFechaNoEntrega());
        assertEquals(ReportanteNoEntrega.CHOFER, entrega.getNoEntregaReportadaPor());
        // Sigue asociada a la ruta: la donación está arriba del camión y no se replanifica todavía
        assertEquals("ruta-1", entrega.getRutaId());
    }

    @Test
    void soloSePuedeMarcarFallidaUnaEntregaEnTraslado() {
        Entrega entrega = entregaEnTraslado("ruta-1");
        entrega.setEstadoEntrega(EstadoEntrega.ENTREGADA);

        assertThrows(EstadoInvalidoException.class,
                () -> entrega.marcarNoRecibida("motivo", ReportanteNoEntrega.CHOFER));
    }

    @Test
    void alVolverAlDepositoQuedaPendienteYSinRuta() {
        Entrega entrega = entregaEnTraslado("ruta-1");
        entrega.setPatenteCamion("AB123CD");
        entrega.marcarNoRecibida("Nadie pudo recibir", ReportanteNoEntrega.CHOFER);

        entrega.regresarADeposito();

        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstadoEntrega());
        assertNull(entrega.getRutaId());
        assertNull(entrega.getPatenteCamion());
    }

    @Test
    void elChoferInformaUnaEntregaDeSuRutaEnCurso() {
        when(entregaRepository.findById("ent-1")).thenReturn(entregaEnTraslado("ruta-1"));

        choferService.registrarEntregaFallida(900L, "ent-1", "La entidad estaba cerrada");

        verify(entregaService).marcarNoRecibida("ent-1", "La entidad estaba cerrada", ReportanteNoEntrega.CHOFER);
    }

    @Test
    void elChoferNoPuedeInformarEntregasDeOtraRuta() {
        when(entregaRepository.findById("ent-1")).thenReturn(entregaEnTraslado("otra-ruta"));

        assertThrows(ResourceNotFoundException.class,
                () -> choferService.registrarEntregaFallida(900L, "ent-1", "motivo"));
        verify(entregaService, never()).marcarNoRecibida(any(), any(), any());
    }

    @Test
    void elChoferNoPuedeInformarSiElRecorridoNoEmpezo() {
        ruta.setEstado(EstadoRuta.PLANIFICADA);

        assertThrows(EstadoInvalidoException.class,
                () -> choferService.registrarEntregaFallida(900L, "ent-1", "motivo"));
        verify(entregaService, never()).marcarNoRecibida(any(), any(), any());
    }
}
