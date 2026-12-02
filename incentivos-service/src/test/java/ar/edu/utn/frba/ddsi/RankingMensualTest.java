package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.controllers.RankingMensualController;
import ar.edu.utn.frba.ddsi.controllers.advice.GlobalExceptionHandler;
import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.services.impl.RankingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RankingMensualTest {

    private static final String ZONA = "America/Argentina/Buenos_Aires";
    private static final YearMonth SEPTIEMBRE = YearMonth.of(2026, 9);

    private DonanteRepository donanteRepository;
    private RankingRepository rankingRepository;
    private RankingServiceImpl service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        donanteRepository = mock(DonanteRepository.class);
        rankingRepository = mock(RankingRepository.class);
        service = new RankingServiceImpl(donanteRepository, rankingRepository, ZONA, false, new ar.edu.utn.frba.ddsi.observabilidad.MetricasIncentivos(new io.micrometer.core.instrument.simple.SimpleMeterRegistry()));
        mockMvc = MockMvcBuilders.standaloneSetup(new RankingMensualController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Donante donante(long id, String nombreUsuario, LocalDateTime... misionesCompletadas) {
        List<Mision> misiones = new ArrayList<>();
        for (LocalDateTime fecha : misionesCompletadas) {
            HabilDonador mision = new HabilDonador();
            mision.setEstado(EstadoMision.COMPLETADA);
            mision.setFechaCompletada(fecha);
            misiones.add(mision);
        }
        HabilDonador enCurso = new HabilDonador();
        enCurso.setEstado(EstadoMision.EN_CURSO);
        misiones.add(enCurso);
        Categoria categoria = new Categoria();
        categoria.setMisiones(misiones);
        Donante donante = new Donante();
        donante.setId(id);
        donante.setNombreUsuario(nombreUsuario);
        donante.setCategorias(new ArrayList<>(List.of(categoria)));
        return donante;
    }

    private LocalDateTime en(YearMonth mes, int dia) {
        return mes.atDay(dia).atTime(12, 0);
    }

    @Test
    void ordenaPorMisionesDelMesYDejaAfueraAQuienNoCompletoNinguna() {
        Donante ana = donante(1, "ana", en(SEPTIEMBRE, 3));
        Donante beto = donante(2, "beto", en(SEPTIEMBRE, 1), en(SEPTIEMBRE, 10), en(SEPTIEMBRE, 30));
        Donante caro = donante(3, "caro", en(SEPTIEMBRE.minusMonths(1), 15), en(SEPTIEMBRE.plusMonths(1), 1));
        Donante dani = donante(4, "dani", en(SEPTIEMBRE, 20));

        Ranking ranking = Ranking.calcular(SEPTIEMBRE, List.of(dani, caro, ana, beto));

        List<PosicionRanking> posiciones = ranking.getPosiciones();
        assertEquals(3, posiciones.size());
        assertEquals(List.of("beto", "ana", "dani"), posiciones.stream().map(PosicionRanking::getNombreUsuario).toList());
        assertEquals(List.of(1, 2, 3), posiciones.stream().map(PosicionRanking::getPosicion).toList());
        assertEquals(List.of(3, 1, 1), posiciones.stream().map(PosicionRanking::getMisionesCompletadas).toList());
        assertTrue(posiciones.stream().allMatch(p -> p.getMes().equals(SEPTIEMBRE)));
    }

    @Test
    void elCierreDeMesCalculaElMesAnterior() {
        YearMonth anterior = YearMonth.now(ZoneId.of(ZONA)).minusMonths(1);
        Donante ana = donante(1, "ana", en(anterior, 28));
        Donante beto = donante(2, "beto", LocalDateTime.now(ZoneId.of(ZONA)));
        when(donanteRepository.findAll()).thenReturn(List.of(ana, beto));

        service.calcularRankingDelMesAnterior();

        ArgumentCaptor<Ranking> guardado = ArgumentCaptor.forClass(Ranking.class);
        verify(rankingRepository).save(guardado.capture());
        assertEquals(anterior, guardado.getValue().getMes());
        assertEquals(List.of("ana"), guardado.getValue().getPosiciones().stream().map(PosicionRanking::getNombreUsuario).toList());
    }

    @Test
    void elTopTresDevuelveSoloLosTresPrimeros() {
        List<Donante> donantes = List.of(
                donante(1, "ana", en(SEPTIEMBRE, 1)),
                donante(2, "beto", en(SEPTIEMBRE, 1), en(SEPTIEMBRE, 2)),
                donante(3, "caro", en(SEPTIEMBRE, 1), en(SEPTIEMBRE, 2), en(SEPTIEMBRE, 3)),
                donante(4, "dani", en(SEPTIEMBRE, 1), en(SEPTIEMBRE, 2), en(SEPTIEMBRE, 3), en(SEPTIEMBRE, 4)));
        when(rankingRepository.obtenerRankingMes(SEPTIEMBRE)).thenReturn(Ranking.calcular(SEPTIEMBRE, donantes));

        Ranking top = service.obtenerTopTres(SEPTIEMBRE);

        assertEquals(List.of("dani", "caro", "beto"), top.getPosiciones().stream().map(PosicionRanking::getNombreUsuario).toList());
    }

    @Test
    void unDonanteQueNoEstaEnElRankingDa404() {
        when(rankingRepository.posicionDelDonante(SEPTIEMBRE, 9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.posicionDelDonante(SEPTIEMBRE, 9L));
    }

    @Test
    void elPostSinMesCalculaElMesAnteriorYDevuelveLosDatosDelRanking() throws Exception {
        YearMonth anterior = YearMonth.now(ZoneId.of(ZONA)).minusMonths(1);
        when(donanteRepository.findAll()).thenReturn(List.of(donante(7, "ana", en(anterior, 5))));

        mockMvc.perform(post("/incentivos-service/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value(anterior.toString()))
                .andExpect(jsonPath("$.posiciones[0].posicion").value(1))
                .andExpect(jsonPath("$.posiciones[0].idDonante").value(7))
                .andExpect(jsonPath("$.posiciones[0].nombreUsuario").value("ana"))
                .andExpect(jsonPath("$.posiciones[0].misionesCompletadas").value(1));
    }

    @Test
    void elPostConMesCalculaEseMes() throws Exception {
        when(donanteRepository.findAll()).thenReturn(List.of(donante(7, "ana", en(SEPTIEMBRE, 5))));

        mockMvc.perform(post("/incentivos-service/ranking").param("mes", "2026-09"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value("2026-09"))
                .andExpect(jsonPath("$.posiciones[0].nombreUsuario").value("ana"));
        verify(rankingRepository).save(any(Ranking.class));
    }

    @Test
    void elHistorialDevuelveLosMesesConRanking() throws Exception {
        when(rankingRepository.mesesConRanking()).thenReturn(List.of(YearMonth.of(2026, 9), YearMonth.of(2026, 8)));

        mockMvc.perform(get("/incentivos-service/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("2026-09"))
                .andExpect(jsonPath("$[1]").value("2026-08"));
    }
}
