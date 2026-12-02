package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.clients.DonacionRemotaMapper;
import ar.edu.utn.frba.ddsi.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.clients.dto.CategoriaRemotaDTO;
import ar.edu.utn.frba.ddsi.clients.dto.DonacionSegmentadaRemotaDTO;
import ar.edu.utn.frba.ddsi.clients.dto.DonacionesSegmentadasRemotasDTO;
import ar.edu.utn.frba.ddsi.clients.dto.ItemDonacionRemotoDTO;
import ar.edu.utn.frba.ddsi.clients.dto.SubcategoriaRemotaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.TipoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Completitud;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.DonacionesExitosas;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Racha;
import ar.edu.utn.frba.ddsi.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import ar.edu.utn.frba.ddsi.services.NotificacionIncentivosService;
import ar.edu.utn.frba.ddsi.services.impl.DonacionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class FlujoIncentivosTest {

    private DonanteRepository donanteRepository;
    private InsigniaService insigniaService;
    private NotificacionIncentivosService notificaciones;
    private DonacionServiceImpl service;
    private Donante donante;
    private Categoria colaborador;
    private Categoria sostenedor;
    private final List<DonacionSegmentadaRemotaDTO> remotas = new ArrayList<>();

    @BeforeEach
    void setUp() {
        HabilDonador habilDonador = new HabilDonador();
        habilDonador.setCantidadBienesNecesaria(10);
        Completitud completitud = new Completitud();
        completitud.setCantidadCategoriasNecesarias(2);
        Racha racha = new Racha();
        racha.setCantidadMesesParaRacha(3);
        DonacionesExitosas exitosas = new DonacionesExitosas();
        exitosas.setCantidadDonacionesExitosasNecesarias(3);

        colaborador = categoria(TipoCategoria.COLABORADOR, habilDonador, completitud);
        sostenedor = categoria(TipoCategoria.SOSTENEDOR, racha, exitosas);
        colaborador.esLaActual();

        donante = new Donante();
        donante.setId(1L);
        donante.setDonaciones(new ArrayList<>());
        donante.setCategorias(new ArrayList<>(List.of(colaborador, sostenedor)));

        donanteRepository = mock(DonanteRepository.class);
        when(donanteRepository.findById(1L)).thenReturn(donante);
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        when(donacionRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        DonacionesClient donacionesClient = mock(DonacionesClient.class);
        when(donacionesClient.obtenerDonacionesPorDonante(1L))
                .thenAnswer(inv -> new DonacionesSegmentadasRemotasDTO(1L, List.copyOf(remotas)));
        when(donacionesClient.obtenerSubcategoria(any())).thenAnswer(inv -> {
            Long idSubcategoria = inv.getArgument(0);
            return new SubcategoriaRemotaDTO(idSubcategoria,
                    new CategoriaRemotaDTO(idSubcategoria * 10, "categoria" + idSubcategoria), "sub" + idSubcategoria, "UNIDADES");
        });

        insigniaService = mock(InsigniaService.class);
        notificaciones = mock(NotificacionIncentivosService.class);
        service = new DonacionServiceImpl(donanteRepository, donacionRepository, insigniaService,
                donacionesClient, new DonacionRemotaMapper(), notificaciones, new ar.edu.utn.frba.ddsi.observabilidad.MetricasIncentivos(new io.micrometer.core.instrument.simple.SimpleMeterRegistry()));
    }

    private Categoria categoria(TipoCategoria tipo, Mision... misiones) {
        for (Mision mision : misiones) {
            mision.setEstado(EstadoMision.SIN_EMPEZAR);
            mision.setInsignia(new Insignia(null, "Insignia " + mision.getClass().getSimpleName(), null, null));
        }
        Categoria categoria = new Categoria();
        categoria.setTipoCategoria(tipo);
        categoria.setEstado(EstadoCategoria.BLOQUEADA);
        categoria.setMisiones(new ArrayList<>(List.of(misiones)));
        return categoria;
    }

    private void donar(long idSegmentada, long idSubcategoria, float cantidad) {
        remotas.add(new DonacionSegmentadaRemotaDTO(idSegmentada, idSegmentada, 1L, idSubcategoria,
                List.of(new ItemDonacionRemotoDTO(idSegmentada, idSegmentada, (double) cantidad)),
                (double) cantidad, "UNIDADES", "EN_DEPOSITO", LocalDate.now()));
    }

    @Test
    void alActivarUnaCategoriaArrancaSuPrimeraMision() {
        assertEquals(EstadoCategoria.ACTUAL, colaborador.getEstado());
        assertNotNull(colaborador.getFechaInicio());
        Mision primera = colaborador.getMisiones().get(0);
        assertEquals(EstadoMision.EN_CURSO, primera.getEstado());
        assertNotNull(primera.getFechaIniciada());
        assertEquals(EstadoMision.SIN_EMPEZAR, colaborador.getMisiones().get(1).getEstado());
    }

    @Test
    void completarUnaMisionArrancaLaSiguienteYNotifica() {
        donar(100L, 1L, 12f);

        service.chequearEstadoMisionYCategoria(1L);

        List<Mision> misiones = colaborador.getMisiones();
        assertEquals(EstadoMision.COMPLETADA, misiones.get(0).getEstado());
        assertNotNull(misiones.get(0).getFechaCompletada());
        assertEquals(EstadoMision.EN_CURSO, misiones.get(1).getEstado());
        assertNotNull(misiones.get(1).getFechaIniciada());
        verify(insigniaService).publicarInsignia(any(), any(Insignia.class));
        verify(notificaciones).notificarMisionCompletada(eq(1L), any(Mision.class));
        verify(notificaciones, never()).notificarCambioCategoria(any(), any());
    }

    @Test
    void completarLaCategoriaPasaASostenedorConSuPrimeraMisionEnCurso() {
        donar(100L, 1L, 12f);
        service.chequearEstadoMisionYCategoria(1L);
        donar(101L, 2L, 1f);
        service.chequearEstadoMisionYCategoria(1L);

        assertEquals(EstadoCategoria.COMPLETADA, colaborador.getEstado());
        assertNotNull(colaborador.getFechaCompletada());
        assertEquals(EstadoCategoria.ACTUAL, sostenedor.getEstado());
        assertEquals(EstadoMision.EN_CURSO, sostenedor.getMisiones().get(0).getEstado());
        verify(notificaciones).notificarCambioCategoria(1L, sostenedor);

        assertDoesNotThrow(() -> service.chequearEstadoMisionYCategoria(1L));
    }

    @Test
    void unaMisionCompletadaNoSeRecalculaNiPisaSuFecha() {
        donar(100L, 1L, 12f);
        service.chequearEstadoMisionYCategoria(1L);
        Mision habilDonador = colaborador.getMisiones().get(0);
        LocalDateTime fecha = habilDonador.getFechaCompletada();

        habilDonador.chequearProgreso(donante);

        assertEquals(fecha, habilDonador.getFechaCompletada());
    }

    @Test
    void conTodasLasCategoriasCompletadasNoFalla() {
        donante.getCategorias().forEach(categoria -> {
            categoria.setEstado(EstadoCategoria.COMPLETADA);
            categoria.getMisiones().forEach(mision -> mision.setEstado(EstadoMision.COMPLETADA));
        });

        assertDoesNotThrow(() -> service.chequearEstadoMisionYCategoria(1L));
        verify(donanteRepository).save(donante);
    }

    @Test
    void unaCategoriaBloqueadaNoSeCompletaAunqueSusMisionesEstenHechas() {
        sostenedor.getMisiones().forEach(mision -> mision.setEstado(EstadoMision.COMPLETADA));

        Categoria resultado = sostenedor.chequearCategoria(donante);

        assertSame(sostenedor, resultado);
        assertEquals(EstadoCategoria.BLOQUEADA, sostenedor.getEstado());
    }
}
