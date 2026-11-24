package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.dtos.AltaDonanteRequest;
import ar.edu.utn.frba.ddsi.dtos.MetricasDonanteDTO;
import ar.edu.utn.frba.ddsi.dtos.MisionActualDTO;
import ar.edu.utn.frba.ddsi.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.TipoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.CategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.models.entities.Notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.services.impl.DonanteIncentivosServiceImpl;
import ar.edu.utn.frba.ddsi.services.impl.InsigniaServiceImpl;
import ar.edu.utn.frba.ddsi.services.impl.PlanDeMisiones;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DonanteIncentivosTest {

    private DonanteRepository donanteRepository;
    private InsigniaRepository insigniaRepository;
    private DonanteIncentivosServiceImpl service;
    private final Map<String, Insignia> catalogo = new HashMap<>();

    @BeforeEach
    void setUp() {
        donanteRepository = mock(DonanteRepository.class);
        insigniaRepository = mock(InsigniaRepository.class);
        when(insigniaRepository.findByNombre(anyString()))
                .thenAnswer(inv -> Optional.ofNullable(catalogo.get((String) inv.getArgument(0))));
        when(insigniaRepository.save(any(Insignia.class))).thenAnswer(inv -> {
            Insignia insignia = inv.getArgument(0);
            catalogo.put(insignia.getNombre(), insignia);
            return insignia;
        });
        service = new DonanteIncentivosServiceImpl(donanteRepository, new PlanDeMisiones(insigniaRepository));
    }

    private Donante registrar(long id) {
        service.registrar(new AltaDonanteRequest(id, "ana", "ana@mail.com", MedioNotificacion.EMAIL));
        ArgumentCaptor<Donante> guardado = ArgumentCaptor.forClass(Donante.class);
        verify(donanteRepository, atLeastOnce()).save(guardado.capture());
        return guardado.getValue();
    }

    @Test
    void elAltaArmaLasTresCategoriasConLaPrimeraMisionEnCurso() {
        Donante donante = registrar(1L);

        assertEquals(3, donante.getCategorias().size());
        Categoria colaborador = donante.getCategorias().get(0);
        assertEquals(TipoCategoria.COLABORADOR, colaborador.getTipoCategoria());
        assertEquals(EstadoCategoria.ACTUAL, colaborador.getEstado());
        assertEquals(EstadoMision.EN_CURSO, colaborador.getMisiones().get(0).getEstado());
        assertEquals(EstadoCategoria.BLOQUEADA, donante.getCategorias().get(1).getEstado());
        assertEquals(EstadoCategoria.BLOQUEADA, donante.getCategorias().get(2).getEstado());
        donante.getCategorias().forEach(c -> c.getMisiones().forEach(m -> assertNotNull(m.getInsignia())));
        assertTrue(donante.getInsigniasVisibles());
    }

    @Test
    void lasInsigniasSonUnCatalogoQueSeReutilizaEntreDonantes() {
        Donante primero = registrar(1L);
        int insigniasCreadas = catalogo.size();
        Donante segundo = registrar(2L);

        assertEquals(insigniasCreadas, catalogo.size());
        assertSame(primero.getCategorias().get(0).getMisiones().get(0).getInsignia(),
                segundo.getCategorias().get(0).getMisiones().get(0).getInsignia());
    }

    @Test
    void unDonanteYaRegistradoNoSePuedeVolverADarDeAlta() {
        when(donanteRepository.existsById(1L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.registrar(new AltaDonanteRequest(1L, "ana", "ana@mail.com", MedioNotificacion.EMAIL)));
    }

    @Test
    void lasMetricasCuentanElPeriodoActualYElAcumulado() {
        Donante donante = registrar(1L);
        donante.setDonaciones(new ArrayList<>(List.of(
                donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, 5, 1L),
                donacion(LocalDate.now().minusMonths(3), EstadoDonacion.ENTREGADA, 7, 2L),
                donacion(LocalDate.now(), EstadoDonacion.EN_CAMINO, 2, 1L))));
        when(donanteRepository.findById(1L)).thenReturn(donante);

        MetricasDonanteDTO metricas = service.metricas(1L);

        assertEquals(TipoCategoria.COLABORADOR, metricas.categoriaActual());
        assertEquals(2, metricas.donacionesPeriodo());
        assertEquals(3, metricas.donacionesTotales());
        assertEquals(1, metricas.donacionesEntregadasPeriodo());
        assertEquals(2, metricas.donacionesEntregadasTotales());
        assertEquals(14, metricas.bienesDonadosTotales());
        assertEquals(2, metricas.categoriasDeBienesDistintas());
    }

    @Test
    void laMisionActualMuestraElProgresoYLoQueFalta() {
        Donante donante = registrar(1L);
        Mision primera = donante.getCategorias().get(0).getMisiones().get(0);
        primera.setProgreso(40);
        when(donanteRepository.findById(1L)).thenReturn(donante);

        MisionActualDTO mision = service.misionActual(1L);

        assertEquals("HabilDonador", mision.tipoMision());
        assertEquals(TipoCategoria.COLABORADOR, mision.categoria());
        assertEquals(40, mision.progreso());
        assertEquals(60, mision.distanciaAObjetivo());
    }

    @Test
    void siElDonanteOcultaSusInsigniasElPerfilPublicoNoLasMuestra() {
        Donante donante = new Donante();
        donante.setId(1L);
        donante.setInsigniasVisibles(false);
        when(donanteRepository.findById(1L)).thenReturn(donante);
        when(insigniaRepository.buscarInsigniasObtenidas(1L)).thenReturn(List.of(new Insignia(1L, "Hábil Donador I", null, null)));
        InsigniaServiceImpl insignias = new InsigniaServiceImpl(insigniaRepository, donanteRepository, "http://localhost",
                org.springframework.web.client.RestClient.builder(), new ar.edu.utn.frba.ddsi.observabilidad.MetricasIncentivos(new io.micrometer.core.instrument.simple.SimpleMeterRegistry()));

        assertTrue(insignias.buscarInsigniasVisibles(1L).isEmpty());
        assertEquals(1, insignias.buscarInsigniasObtenidas(1L).size());

        donante.setInsigniasVisibles(true);
        assertEquals(1, insignias.buscarInsigniasVisibles(1L).size());
    }

    private Donacion donacion(LocalDate fecha, EstadoDonacion estado, long cantidad, long idCategoria) {
        CategoriaBien categoria = new CategoriaBien();
        categoria.setId(idCategoria);
        SubcategoriaBien subcategoria = new SubcategoriaBien();
        subcategoria.setCategoria(categoria);
        Bien bien = new Bien();
        bien.setSubcategoria(subcategoria);
        ItemDonacion item = new ItemDonacion();
        item.setBien(bien);
        item.setCantidad(cantidad);
        Donacion donacion = new Donacion();
        donacion.setFecha(fecha);
        donacion.setEstado(estado);
        donacion.setItemsDonacion(new ArrayList<>(List.of(item)));
        return donacion;
    }

    @Test
    void laPrimeraMisionDelPlanEsHabilDonador() {
        Donante donante = registrar(1L);

        assertInstanceOf(HabilDonador.class, donante.getCategorias().get(0).getMisiones().get(0));
    }
}
