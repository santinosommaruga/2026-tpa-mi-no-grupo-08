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
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Completitud;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import ar.edu.utn.frba.ddsi.services.NotificacionIncentivosService;
import ar.edu.utn.frba.ddsi.services.impl.DonacionServiceImpl;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class IntegracionDonacionesTest {

    private DonanteRepository donanteRepository;
    private DonacionesClient donacionesClient;
    private DonacionServiceImpl service;
    private Donante donante;
    private HabilDonador habilDonador;
    private final List<DonacionSegmentadaRemotaDTO> remotas = new ArrayList<>();

    @BeforeEach
    void setUp() {
        habilDonador = new HabilDonador();
        habilDonador.setCantidadBienesNecesaria(10);
        habilDonador.setEstado(EstadoMision.EN_CURSO);
        Completitud completitud = new Completitud();
        completitud.setCantidadCategoriasNecesarias(2);
        completitud.setEstado(EstadoMision.SIN_EMPEZAR);

        Categoria colaborador = new Categoria();
        colaborador.setTipoCategoria(TipoCategoria.COLABORADOR);
        colaborador.setEstado(EstadoCategoria.ACTUAL);
        colaborador.setMisiones(new ArrayList<>(List.of(habilDonador, completitud)));

        donante = new Donante();
        donante.setId(1L);
        donante.setCategorias(new ArrayList<>(List.of(colaborador)));
        donante.setDonaciones(new ArrayList<>());

        donanteRepository = mock(DonanteRepository.class);
        when(donanteRepository.findById(1L)).thenReturn(donante);
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        when(donacionRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        donacionesClient = mock(DonacionesClient.class);
        when(donacionesClient.obtenerDonacionesPorDonante(1L))
                .thenAnswer(inv -> new DonacionesSegmentadasRemotasDTO(1L, List.copyOf(remotas)));
        when(donacionesClient.obtenerSubcategoria(any())).thenAnswer(inv -> {
            Long idSubcategoria = inv.getArgument(0);
            return new SubcategoriaRemotaDTO(idSubcategoria,
                    new CategoriaRemotaDTO(idSubcategoria * 10, "categoria" + idSubcategoria), "sub" + idSubcategoria, "UNIDADES");
        });

        service = new DonacionServiceImpl(donanteRepository, donacionRepository, mock(InsigniaService.class),
                donacionesClient, new DonacionRemotaMapper(), mock(NotificacionIncentivosService.class), new ar.edu.utn.frba.ddsi.observabilidad.MetricasIncentivos(new io.micrometer.core.instrument.simple.SimpleMeterRegistry()));
    }

    private void donar(long idSegmentada, long idSubcategoria, float cantidad, String estado) {
        remotas.add(new DonacionSegmentadaRemotaDTO(idSegmentada, 1000L, 1L, idSubcategoria,
                List.of(new ItemDonacionRemotoDTO(idSegmentada * 10, idSegmentada * 7, (double) cantidad)),
                (double) cantidad, "UNIDADES", estado, LocalDate.of(2026, 10, 1)));
    }

    @Test
    void lasDonacionesSegmentadasSeTraducenALaCopiaLocal() {
        donar(100L, 1L, 12f, "ENTREGADA");
        donar(101L, 2L, 3f, "EN_CAMINO");

        service.chequearEstadoMisionYCategoria(1L);

        assertEquals(2, donante.getDonaciones().size());
        Donacion entregada = donante.getDonaciones().get(0);
        assertEquals(100L, entregada.getId());
        assertEquals(EstadoDonacion.ENTREGADA, entregada.getEstado());
        assertEquals(LocalDate.of(2026, 10, 1), entregada.getFecha());
        ItemDonacion item = entregada.getItemsDonacion().get(0);
        assertEquals(12L, item.getCantidad());
        assertEquals(10L, item.getBien().getSubcategoria().getCategoria().getId());
        assertEquals(EstadoDonacion.EN_CAMINO, donante.getDonaciones().get(1).getEstado());
    }

    @Test
    void unaSegmentadaConVariosItemsUsaLaCantidadTotalYElBienDeLosItems() {
        remotas.add(new DonacionSegmentadaRemotaDTO(100L, 1000L, 1L, 1L,
                List.of(new ItemDonacionRemotoDTO(1L, 70L, 5.0), new ItemDonacionRemotoDTO(2L, 71L, 7.5)),
                12.5, "UNIDADES", "ENTREGADA", LocalDate.of(2026, 10, 1)));

        service.chequearEstadoMisionYCategoria(1L);

        ItemDonacion item = donante.getDonaciones().get(0).getItemsDonacion().get(0);
        assertEquals(12L, item.getCantidad());
        assertEquals(70L, item.getBien().getId());
        assertEquals(10L, item.getBien().getSubcategoria().getCategoria().getId());
    }

    @Test
    void unaSegmentadaSinItemsSeGuardaSinBien() {
        remotas.add(new DonacionSegmentadaRemotaDTO(100L, 1000L, 1L, 1L, List.of(), 3.0,
                "UNIDADES", "EN_DEPOSITO", LocalDate.of(2026, 10, 1)));

        service.chequearEstadoMisionYCategoria(1L);

        ItemDonacion item = donante.getDonaciones().get(0).getItemsDonacion().get(0);
        assertEquals(3L, item.getCantidad());
        assertNull(item.getBien());
    }

    @Test
    void unaDonacionQueCumpleLaMisionActualLaCompleta() {
        donar(100L, 1L, 12f, "EN_DEPOSITO");

        service.chequearEstadoMisionYCategoria(1L);

        assertEquals(EstadoMision.COMPLETADA, habilDonador.getEstado());
        verify(donanteRepository).save(donante);
    }

    @Test
    void seConsultaUnaSolaVezCadaSubcategoria() {
        donar(100L, 1L, 1f, "EN_DEPOSITO");
        donar(101L, 1L, 1f, "EN_DEPOSITO");
        donar(102L, 1L, 1f, "EN_DEPOSITO");

        service.chequearEstadoMisionYCategoria(1L);

        verify(donacionesClient, times(1)).obtenerSubcategoria(1L);
    }

    @Test
    void siDonacionesNoRespondeNoSeRecalculaNiSeGuardaYAvisaParaReintentar() {
        when(donacionesClient.obtenerDonacionesPorDonante(1L)).thenThrow(mock(FeignException.class));

        // La excepción hace que el mensaje de RabbitMQ se reintente más tarde en lugar de perderse
        assertThrows(ar.edu.utn.frba.ddsi.exceptions.ServicioNoDisponibleException.class, () -> service.chequearEstadoMisionYCategoria(1L));

        verify(donanteRepository, never()).save(any());
    }
}
