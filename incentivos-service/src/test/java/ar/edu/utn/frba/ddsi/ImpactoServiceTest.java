package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.dtos.DonacionEntregadaEvent;
import ar.edu.utn.frba.ddsi.dtos.ImpactoDonanteDTO;
import ar.edu.utn.frba.ddsi.dtos.ImpactoMensualDTO;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EntregaRecibida;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.EntregaRecibidaRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.services.impl.ImpactoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ImpactoServiceTest {
    private static final YearMonth ESTE_MES = YearMonth.now(ZoneId.of("America/Argentina/Buenos_Aires"));

    private DonanteRepository donanteRepository;
    private EntregaRecibidaRepository entregaRepository;
    private InsigniaRepository insigniaRepository;
    private RankingRepository rankingRepository;
    private ImpactoServiceImpl service;

    @BeforeEach
    void setUp() {
        donanteRepository = mock(DonanteRepository.class);
        entregaRepository = mock(EntregaRecibidaRepository.class);
        insigniaRepository = mock(InsigniaRepository.class);
        rankingRepository = mock(RankingRepository.class);
        service = new ImpactoServiceImpl(donanteRepository, entregaRepository, insigniaRepository, rankingRepository);
        when(rankingRepository.mesesConRanking()).thenReturn(List.of());
        when(insigniaRepository.buscarInsigniasObtenidas(7L)).thenReturn(List.of());
        when(entregaRepository.buscarPorDonante(7L)).thenReturn(List.of());
    }

    private Donacion donacion(long id, LocalDate fecha, long cantidad) {
        Donacion donacion = new Donacion();
        donacion.setId(id);
        donacion.setFecha(fecha);
        ItemDonacion item = new ItemDonacion();
        item.setCantidad(cantidad);
        donacion.setItemsDonacion(List.of(item));
        return donacion;
    }

    private void donanteCon(Donacion... donaciones) {
        Donante donante = new Donante();
        donante.setId(7L);
        donante.setDonaciones(List.of(donaciones));
        when(donanteRepository.findById(7L)).thenReturn(donante);
    }

    @Test
    void registrarEntregaGuardaLaEntidadYLaFecha() {
        service.registrarEntrega(new DonacionEntregadaEvent(7L, 20L, 3L, LocalDateTime.of(2026, 11, 10, 15, 30)));

        ArgumentCaptor<EntregaRecibida> guardada = ArgumentCaptor.forClass(EntregaRecibida.class);
        verify(entregaRepository).save(guardada.capture());
        assertEquals(new EntregaRecibida(20L, 7L, 3L, LocalDate.of(2026, 11, 10)), guardada.getValue());
    }

    @Test
    void registrarEntregaSinDonacionNoGuardaNada() {
        service.registrarEntrega(new DonacionEntregadaEvent(7L, null, 3L, LocalDateTime.now()));

        verify(entregaRepository, never()).save(any());
    }

    @Test
    void impactoSumaTotalesOrganizacionesEInsignias() {
        donanteCon(donacion(1, ESTE_MES.atDay(1), 10), donacion(2, ESTE_MES.atDay(2), 5));
        when(entregaRepository.buscarPorDonante(7L)).thenReturn(List.of(
                new EntregaRecibida(1L, 7L, 3L, ESTE_MES.atDay(5)), new EntregaRecibida(2L, 7L, 4L, ESTE_MES.atDay(6))));
        when(entregaRepository.contarOrganizacionesAsistidas(7L)).thenReturn(2L);
        when(insigniaRepository.buscarInsigniasObtenidas(7L)).thenReturn(List.of(new Insignia(), new Insignia(), new Insignia()));

        ImpactoDonanteDTO impacto = service.impacto(7L);

        assertEquals(2, impacto.donacionesTotales());
        assertEquals(2, impacto.donacionesEntregadas());
        assertEquals(2, impacto.organizacionesAsistidas());
        assertEquals(15, impacto.bienesDonados());
        assertEquals(3, impacto.insigniasObtenidas());
        assertNull(impacto.posicionRanking());
    }

    @Test
    void laEvolucionTraeSeisMesesConCeroEnLosMesesSinActividad() {
        donanteCon(donacion(1, ESTE_MES.atDay(1), 1), donacion(2, ESTE_MES.minusMonths(2).atDay(10), 1),
                donacion(3, ESTE_MES.minusMonths(2).atDay(20), 1), donacion(4, ESTE_MES.minusMonths(9).atDay(1), 1));
        when(entregaRepository.buscarPorDonante(7L)).thenReturn(List.of(new EntregaRecibida(2L, 7L, 3L, ESTE_MES.atDay(3))));

        List<ImpactoMensualDTO> evolucion = service.impacto(7L).evolucion();

        assertEquals(6, evolucion.size());
        assertEquals(ESTE_MES.minusMonths(5), evolucion.get(0).mes());
        assertEquals(new ImpactoMensualDTO(ESTE_MES.minusMonths(2), 2, 0), evolucion.get(3));
        assertEquals(new ImpactoMensualDTO(ESTE_MES, 1, 1), evolucion.get(5));
        // La donación de hace 9 meses queda fuera del gráfico pero cuenta en el total
        assertEquals(4, service.impacto(7L).donacionesTotales());
    }

    @Test
    void tomaLaPosicionDelRankingMasRecienteEnElQueAparece() {
        donanteCon();
        YearMonth octubre = YearMonth.of(2026, 10);
        YearMonth septiembre = YearMonth.of(2026, 9);
        PosicionRanking posicion = new PosicionRanking();
        posicion.setMes(septiembre);
        posicion.setPosicion(4);
        when(rankingRepository.mesesConRanking()).thenReturn(List.of(septiembre, octubre));
        when(rankingRepository.posicionDelDonante(octubre, 7L)).thenReturn(Optional.empty());
        when(rankingRepository.posicionDelDonante(septiembre, 7L)).thenReturn(Optional.of(posicion));

        ImpactoDonanteDTO impacto = service.impacto(7L);

        assertEquals(4, impacto.posicionRanking());
        assertEquals(septiembre, impacto.mesRanking());
    }
}
