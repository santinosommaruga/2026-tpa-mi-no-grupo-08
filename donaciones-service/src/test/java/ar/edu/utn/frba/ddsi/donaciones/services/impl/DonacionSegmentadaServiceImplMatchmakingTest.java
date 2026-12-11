package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.DonacionPendienteAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaCruce;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestasDashboardResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.TipoBienEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.SegmentadorDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.AlgoritmoCompatibilidadSemantica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.AlgoritmoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.AlgoritmoPrioridadSubAtendidos;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoEstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoEstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NotificacionAsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SubcategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DonacionSegmentadaServiceImplMatchmakingTest {

    @Mock
    private DonanteService donanteService;
    @Mock
    private SubcategoriaService subcategoriaService;
    @Mock
    private DonacionService donacionService;
    @Mock
    private SegmentadorDonaciones segmentadorDonaciones;
    @Mock
    private ItemDonacionService itemDonacionService;
    @Mock
    private BienService bienService;
    @Mock
    private DonacionSegmentadaRepository donacionSegmentadaRepository;
    @Mock
    private NecesidadRepository necesidadRepository;
    @Mock
    private PropuestaAsignacionRepository propuestaAsignacionRepository;
    @Mock
    private NotificacionAsignacionService notificacionAsignacionService;

    @Captor
    private ArgumentCaptor<List<PropuestaAsignacion>> propuestasCaptor;

    private AlgoritmoCompatibilidadSemantica algoritmoSemantico;
    private AlgoritmoPrioridadSubAtendidos algoritmoSubAtendidos;
    private List<AlgoritmoMatchmaking> dosAlgoritmosBase;

    private Subcategoria subcategoriaAlimentos;
    private Subcategoria subcategoriaRopa;
    private Donante donanteTest;
    private EntidadBeneficiaria entidadTest;

    @BeforeEach
    void setUp() {
        this.algoritmoSemantico = new AlgoritmoCompatibilidadSemantica();
        this.algoritmoSubAtendidos = new AlgoritmoPrioridadSubAtendidos();
        this.dosAlgoritmosBase = List.of(algoritmoSemantico, algoritmoSubAtendidos);

        Categoria categoriaAlimentos = new Categoria(1L, "Alimentos");
        Categoria categoriaRopa = new Categoria(2L, "Indumentaria");

        this.subcategoriaAlimentos = new Subcategoria(10L, "Alimentos Secos", categoriaAlimentos, Unidad.KILOGRAMOS);
        this.subcategoriaRopa = new Subcategoria(20L, "Ropa de Invierno", categoriaRopa, Unidad.UNIDADES);

        this.donanteTest = new Donante();
        this.donanteTest.setId(1L);
        this.donanteTest.setNombreORazonSocial("Empresa Donante Test");

        this.entidadTest = new EntidadBeneficiaria(100L, "Comedor Esperanza", "Av. Siempreviva 742", "11223344", null, null, new ArrayList<>());
    }

    private DonacionSegmentadaServiceImpl instanciarServicio(List<AlgoritmoMatchmaking> algoritmos) {
        return new DonacionSegmentadaServiceImpl(
                donanteService,
                subcategoriaService,
                donacionService,
                segmentadorDonaciones,
                itemDonacionService,
                bienService,
                donacionSegmentadaRepository,
                necesidadRepository,
                propuestaAsignacionRepository,
                algoritmos,
                notificacionAsignacionService,
                org.mockito.Mockito.mock(org.springframework.context.ApplicationEventPublisher.class)
        );
    }

    private DonacionSegmentada crearDonacionSegmentada(Long id, Subcategoria subcategoria, Double cantidad, String descripcionBien, TipoEstadoDonacion estado) {
        DonacionSegmentada donacion = new DonacionSegmentada();
        donacion.setId(id);
        donacion.setSubcategoria(subcategoria);
        donacion.setCantidad(cantidad);
        donacion.setEstadoActual(estado);
        donacion.setFechaRegistro(LocalDate.now());
        donacion.setDonante(donanteTest);

        Bien bien = new Bien(id * 10, subcategoria, descripcionBien, TipoBienEnum.NORMAL);
        ItemDonacion item = new ItemDonacion(id * 100, bien, cantidad, false, null, null);
        donacion.setItemsADonar(List.of(item));

        return donacion;
    }

    private Necesidad crearNecesidad(Long id, Subcategoria subcategoria, String descripcion, int cantidad, TipoSolicitud tipoSolicitud, TipoEstadoSolicitud estadoSolicitud, TipoEstadoNecesidad estadoNecesidad) {
        Solicitud solicitud = new Solicitud();
        solicitud.setId(id * 10);
        solicitud.setEntidadSolicitante(entidadTest);
        solicitud.setTipoSolicitud(tipoSolicitud);
        solicitud.setTipoEstadoSolicitud(estadoSolicitud);
        solicitud.setFechaRegistro(LocalDate.now());

        Necesidad necesidad = new Necesidad();
        necesidad.setId(id);
        necesidad.setSubcategoria(subcategoria);
        necesidad.setDescripcion(descripcion);
        necesidad.setCantidad(cantidad);
        necesidad.setSolicitud(solicitud);
        necesidad.setTipoEstadoNecesidad(estadoNecesidad);
        necesidad.setFechaRegistro(LocalDate.now());

        return necesidad;
    }

    @Test
    @DisplayName("1. Debe ejecutar el matchmaking únicamente para donaciones en estado 'EN_DEPOSITO'")
    void debeProcesarUnicamenteDonacionesEnEstadoEnDeposito() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);
        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO)).thenReturn(List.of());

        // Act
        service.procesoMatchmaking();

        // Assert
        verify(donacionSegmentadaRepository, times(1)).findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO);
        verify(propuestaAsignacionRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("2. Una donación únicamente podrá ser evaluada contra necesidades de la misma Subcategoría")
    void debeFiltrarNecesidadesPorMismaSubcategoria() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);

        DonacionSegmentada donacionAlimentos = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 50.0, "Arroz Largo Fino", TipoEstadoDonacion.EN_DEPOSITO
        );

        Necesidad necesidadAlimentos = crearNecesidad(
                10L, subcategoriaAlimentos, "Paquetes de Arroz", 50,
                TipoSolicitud.RECURRENTE, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        Necesidad necesidadRopa = crearNecesidad(
                20L, subcategoriaRopa, "Camperas de abrigo", 10,
                TipoSolicitud.EXTRAORDINARIO, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacionAlimentos));
        when(necesidadRepository.findNecesidadesActivas())
                .thenReturn(List.of(necesidadAlimentos, necesidadRopa));

        // Act
        service.procesoMatchmaking();

        // Assert
        verify(propuestaAsignacionRepository, atLeastOnce()).saveAll(propuestasCaptor.capture());
        List<PropuestaAsignacion> todasLasPropuestas = propuestasCaptor.getAllValues().stream().flatMap(List::stream).toList();

        assertThat(todasLasPropuestas).isNotEmpty();
        // Todas las propuestas deben pertenecer a la necesidad con la misma subcategoría
        assertThat(todasLasPropuestas).allMatch(p -> p.getNecesidad().getId().equals(10L));
        // Ninguna propuesta debe contener la necesidad de subcategoría distinta
        assertThat(todasLasPropuestas).noneMatch(p -> p.getNecesidad().getId().equals(20L));
    }

    @Test
    @DisplayName("3. Los dos algoritmos deben asignar un puntaje (score) normalizado entre 0 y 1")
    void debeAsignarScoreNormalizadoEntreCeroYUno() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);

        DonacionSegmentada donacion = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 100.0, "Leche en polvo", TipoEstadoDonacion.EN_DEPOSITO
        );

        Necesidad necesidad1 = crearNecesidad(
                1L, subcategoriaAlimentos, "Leche en polvo", 100,
                TipoSolicitud.EXTRAORDINARIO, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        Necesidad necesidad2 = crearNecesidad(
                2L, subcategoriaAlimentos, "Harina de trigo", 300,
                TipoSolicitud.RECURRENTE, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacion));
        when(necesidadRepository.findNecesidadesActivas())
                .thenReturn(List.of(necesidad1, necesidad2));

        // Act
        service.procesoMatchmaking();

        // Assert
        verify(propuestaAsignacionRepository, atLeastOnce()).saveAll(propuestasCaptor.capture());
        List<PropuestaAsignacion> propuestas = propuestasCaptor.getAllValues().stream().flatMap(List::stream).toList();

        assertThat(propuestas).isNotEmpty();
        for (PropuestaAsignacion propuesta : propuestas) {
            assertThat(propuesta.getScore())
                    .as("El score de la propuesta debe estar normalizado entre 0.0 y 1.0")
                    .isGreaterThanOrEqualTo(0.0)
                    .isLessThanOrEqualTo(1.0);
        }
    }

    @Test
    @DisplayName("4. Cada algoritmo debe generar un ranking ordenado de mayor a menor con un máximo de diez (10) necesidades")
    void debeGenerarRankingOrdenadoYMaximoDiezPorAlgoritmo() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);

        DonacionSegmentada donacion = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 50.0, "Fideos Guiseros", TipoEstadoDonacion.EN_DEPOSITO
        );

        // Creamos 15 necesidades compatibles para comprobar el límite de 10
        List<Necesidad> quinceNecesidades = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            quinceNecesidades.add(crearNecesidad(
                    (long) i, subcategoriaAlimentos, "Fideos " + i, i * 10,
                    (i % 2 == 0) ? TipoSolicitud.EXTRAORDINARIO : TipoSolicitud.RECURRENTE,
                    TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
            ));
        }

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacion));
        when(necesidadRepository.findNecesidadesActivas())
                .thenReturn(quinceNecesidades);

        // Act
        service.procesoMatchmaking();

        // Assert
        verify(propuestaAsignacionRepository, atLeastOnce()).saveAll(propuestasCaptor.capture());
        List<PropuestaAsignacion> todasLasPropuestas = propuestasCaptor.getAllValues().stream().flatMap(List::stream).toList();

        Map<String, List<PropuestaAsignacion>> porAlgoritmo = todasLasPropuestas.stream()
                .collect(Collectors.groupingBy(PropuestaAsignacion::getNombreAlgoritmo));

        // Verificamos que ambos algoritmos hayan producido como máximo 10 propuestas
        for (Map.Entry<String, List<PropuestaAsignacion>> entry : porAlgoritmo.entrySet()) {
            List<PropuestaAsignacion> ranking = entry.getValue();
            assertThat(ranking.size())
                    .as("El ranking del algoritmo " + entry.getKey() + " no debe superar 10 propuestas")
                    .isLessThanOrEqualTo(10);

            // Verificamos que estén ordenadas descendentemente por score
            for (int i = 0; i < ranking.size() - 1; i++) {
                assertThat(ranking.get(i).getScore())
                        .as("Las propuestas deben estar ordenadas descendentemente por score")
                        .isGreaterThanOrEqualTo(ranking.get(i + 1).getScore());
            }
        }
    }

    @Test
    @DisplayName("5. Debe marcar 'coincideConTodos = true' en las necesidades presentes en el Top 10 de ambos algoritmos")
    void debeMarcarCoincideConTodosCuandoApareceEnAmbosRankings() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);

        DonacionSegmentada donacion = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 100.0, "Leche", TipoEstadoDonacion.EN_DEPOSITO
        );

        // Necesidad 1: Compatible con ambos algoritmos (PENDIENTE y NO_CUBIERTA)
        Necesidad necesidadComun = crearNecesidad(
                1L, subcategoriaAlimentos, "Leche", 100,
                TipoSolicitud.EXTRAORDINARIO, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        // Necesidad 2: Compatible solo con semántico (en subatendidos no matchea si está CUBIERTA)
        Necesidad necesidadSoloSemantica = crearNecesidad(
                2L, subcategoriaAlimentos, "Leche", 100,
                TipoSolicitud.EXTRAORDINARIO, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.CUBIERTA
        );

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacion));
        when(necesidadRepository.findNecesidadesActivas())
                .thenReturn(List.of(necesidadComun, necesidadSoloSemantica));

        // Act
        service.procesoMatchmaking();

        // Assert
        verify(propuestaAsignacionRepository, atLeastOnce()).saveAll(propuestasCaptor.capture());
        List<PropuestaAsignacion> propuestas = propuestasCaptor.getAllValues().stream().flatMap(List::stream).toList();

        // La necesidad común (ID 1) debe tener coincideConTodos = true en todas sus propuestas
        List<PropuestaAsignacion> propuestasComunes = propuestas.stream()
                .filter(p -> p.getNecesidad().getId().equals(1L))
                .toList();
        assertThat(propuestasComunes).isNotEmpty();
        assertThat(propuestasComunes).allMatch(PropuestaAsignacion::isCoincideConTodos);

        // La necesidad que no entró en ambos (ID 2) debe tener coincideConTodos = false
        List<PropuestaAsignacion> propuestasSoloSemanticas = propuestas.stream()
                .filter(p -> p.getNecesidad().getId().equals(2L))
                .toList();
        assertThat(propuestasSoloSemanticas).isNotEmpty();
        assertThat(propuestasSoloSemanticas).allMatch(p -> !p.isCoincideConTodos());
    }

    @Test
    @DisplayName("6. Si no hay coincidencias entre algoritmos, todas las propuestas deben tener 'coincideConTodos = false'")
    void debeTenerCoincideConTodosFalseCuandoNoHayCoincidencias() {
        // Arrange: creamos dos algoritmos simulados con rankings disjuntos
        AlgoritmoMatchmaking algoritmoA = mock(AlgoritmoMatchmaking.class);
        AlgoritmoMatchmaking algoritmoB = mock(AlgoritmoMatchmaking.class);

        DonacionSegmentadaServiceImpl service = instanciarServicio(List.of(algoritmoA, algoritmoB));

        DonacionSegmentada donacion = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 50.0, "Arroz", TipoEstadoDonacion.EN_DEPOSITO
        );

        Necesidad nec1 = crearNecesidad(1L, subcategoriaAlimentos, "Arroz 1", 50, TipoSolicitud.RECURRENTE, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA);
        Necesidad nec2 = crearNecesidad(2L, subcategoriaAlimentos, "Arroz 2", 50, TipoSolicitud.RECURRENTE, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA);

        when(algoritmoA.generarRanking(any(), eq(donacion)))
                .thenReturn(List.of(new PropuestaCruce(donacion, nec1, 0.9, "ALGO_A")));
        when(algoritmoB.generarRanking(any(), eq(donacion)))
                .thenReturn(List.of(new PropuestaCruce(donacion, nec2, 0.8, "ALGO_B")));

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacion));
        when(necesidadRepository.findNecesidadesActivas())
                .thenReturn(List.of(nec1, nec2));

        // Act
        service.procesoMatchmaking();

        // Assert
        verify(propuestaAsignacionRepository, atLeastOnce()).saveAll(propuestasCaptor.capture());
        List<PropuestaAsignacion> propuestas = propuestasCaptor.getAllValues().stream().flatMap(List::stream).toList();

        assertThat(propuestas).hasSize(2);
        // Como no hay intersección entre nec1 y nec2, ninguna coincide con todos
        assertThat(propuestas).allMatch(p -> !p.isCoincideConTodos());
    }

    @Test
    @DisplayName("7. Extensibilidad: el diseño debe permitir incorporar nuevos algoritmos de matchmaking fácilmente")
    void debePermitirExtensibilidadConNuevosAlgoritmos() {
        // Arrange: incorporar un tercer algoritmo simulado cumpliendo Open/Closed
        AlgoritmoMatchmaking tercerAlgoritmoUrgencia = (necesidades, donacion) -> {
            Necesidad primera = necesidades.isEmpty() ? null : necesidades.get(0);
            if (primera == null) return List.of();
            return List.of(new PropuestaCruce(donacion, primera, 0.99, "URGENCIA_GEOGRAFICA"));
        };

        List<AlgoritmoMatchmaking> tresAlgoritmos = List.of(algoritmoSemantico, algoritmoSubAtendidos, tercerAlgoritmoUrgencia);
        DonacionSegmentadaServiceImpl service = instanciarServicio(tresAlgoritmos);

        DonacionSegmentada donacion = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 50.0, "Fideos", TipoEstadoDonacion.EN_DEPOSITO
        );

        Necesidad necesidad = crearNecesidad(
                1L, subcategoriaAlimentos, "Fideos", 50,
                TipoSolicitud.EXTRAORDINARIO, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacion));
        when(necesidadRepository.findNecesidadesActivas())
                .thenReturn(List.of(necesidad));

        // Act
        service.procesoMatchmaking();

        // Assert: se procesaron los 3 algoritmos sin alterar la lógica del servicio
        verify(propuestaAsignacionRepository, atLeastOnce()).saveAll(propuestasCaptor.capture());
        List<PropuestaAsignacion> propuestas = propuestasCaptor.getAllValues().stream().flatMap(List::stream).toList();

        List<String> algoritmosEjecutados = propuestas.stream()
                .map(PropuestaAsignacion::getNombreAlgoritmo)
                .distinct()
                .toList();

        assertThat(algoritmosEjecutados).containsExactlyInAnyOrder(
                "COMPATIBILIDAD_SEMANTICA",
                "PRIORIDAD-SUBATENDIDOS",
                "URGENCIA_GEOGRAFICA"
        );

        // Como la necesidad apareció en los 3 algoritmos, debe marcarse con coincideConTodos = true
        assertThat(propuestas).allMatch(PropuestaAsignacion::isCoincideConTodos);
    }

    @Test
    @DisplayName("8. Las propuestas de asignación deben persistirse con estado inicial vigente, no asignada y fecha actual")
    void debePersistirPropuestasConValoresInicialesCorrectos() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);

        DonacionSegmentada donacion = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 20.0, "Polenta", TipoEstadoDonacion.EN_DEPOSITO
        );

        Necesidad necesidad = crearNecesidad(
                1L, subcategoriaAlimentos, "Polenta", 20,
                TipoSolicitud.RECURRENTE, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacion));
        when(necesidadRepository.findNecesidadesActivas())
                .thenReturn(List.of(necesidad));

        // Act
        service.procesoMatchmaking();

        // Assert
        verify(propuestaAsignacionRepository, atLeastOnce()).saveAll(propuestasCaptor.capture());
        List<PropuestaAsignacion> propuestas = propuestasCaptor.getAllValues().stream().flatMap(List::stream).toList();

        assertThat(propuestas).isNotEmpty();
        for (PropuestaAsignacion propuesta : propuestas) {
            assertThat(propuesta.isAsignada()).isFalse();
            assertThat(propuesta.isVigente()).isTrue();
            assertThat(propuesta.getFechaDeCreacion()).isEqualTo(LocalDate.now());
            assertThat(propuesta.getDonacion()).isEqualTo(donacion);
            assertThat(propuesta.getNecesidad()).isEqualTo(necesidad);
        }
    }

    @Test
    @DisplayName("9. obtenerPropuestasParaDashboard debe devolver cada donación pendiente con sus datos, propuestas, necesidad y entidad beneficiaria")
    void debeDevolverDashboardConDonacionesPendientesYDatosDeEntidadYNecesidad() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);

        DonacionSegmentada donacion1 = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 100.0, "Fideos secos", TipoEstadoDonacion.EN_DEPOSITO
        );
        DonacionSegmentada donacion2SinPropuestas = crearDonacionSegmentada(
                2L, subcategoriaRopa, 15.0, "Camperas", TipoEstadoDonacion.EN_DEPOSITO
        );

        Necesidad necesidad = crearNecesidad(
                10L, subcategoriaAlimentos, "Fideos secos para comedor", 80,
                TipoSolicitud.RECURRENTE, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );
        necesidad.setUnidad(Unidad.KILOGRAMOS);

        PropuestaAsignacion propSemantica = new PropuestaAsignacion(
                100L, donacion1, necesidad, 0.95, "COMPATIBILIDAD_SEMANTICA", true, false, true, LocalDate.now()
        );
        PropuestaAsignacion propSubAtendidos = new PropuestaAsignacion(
                101L, donacion1, necesidad, 0.80, "PRIORIDAD-SUBATENDIDOS", true, false, true, LocalDate.now()
        );

        when(donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO))
                .thenReturn(List.of(donacion1, donacion2SinPropuestas));
        when(propuestaAsignacionRepository.findByVigenteTrue())
                .thenReturn(List.of(propSemantica, propSubAtendidos));

        // Act
        PropuestasDashboardResponse dashboard = service.obtenerPropuestasParaDashboard();

        // Assert
        assertThat(dashboard.donacionesPendientes()).hasSize(2);

        DonacionPendienteAsignacionResponse primera = dashboard.donacionesPendientes().get(0);
        assertThat(primera.idDonacionSegmentada()).isEqualTo(1L);
        assertThat(primera.categoria()).isEqualTo("Alimentos");
        assertThat(primera.subcategoria()).isEqualTo("Alimentos Secos");
        assertThat(primera.nombreDonante()).isEqualTo("Empresa Donante Test");
        assertThat(primera.descripcionBienes()).isEqualTo("Fideos secos");
        // Coincidencias deduplicadas por necesidad, conservando la de mayor score
        assertThat(primera.coincidencias()).hasSize(1);
        assertThat(primera.coincidencias().get(0).id()).isEqualTo(100L);
        assertThat(primera.coincidencias().get(0).nombreEntidadBeneficiaria()).isEqualTo("Comedor Esperanza");
        assertThat(primera.coincidencias().get(0).direccionEntidadBeneficiaria()).isEqualTo("Av. Siempreviva 742");
        assertThat(primera.coincidencias().get(0).descripcionNecesidad()).isEqualTo("Fideos secos para comedor");
        assertThat(primera.porAlgoritmo()).containsKeys("COMPATIBILIDAD_SEMANTICA", "PRIORIDAD-SUBATENDIDOS");

        DonacionPendienteAsignacionResponse segunda = dashboard.donacionesPendientes().get(1);
        assertThat(segunda.idDonacionSegmentada()).isEqualTo(2L);
        assertThat(segunda.coincidencias()).isEmpty();
        assertThat(segunda.porAlgoritmo()).isEmpty();
    }

    @Test
    @DisplayName("10. asignarDonacionDePropuesta debe marcar como no vigentes todas las propuestas de esa donación")
    void debeMarcarPropuestasDeLaDonacionComoNoVigentesAlConfirmar() {
        // Arrange
        DonacionSegmentadaServiceImpl service = instanciarServicio(dosAlgoritmosBase);

        DonacionSegmentada donacion = crearDonacionSegmentada(
                1L, subcategoriaAlimentos, 50.0, "Arroz", TipoEstadoDonacion.EN_DEPOSITO
        );
        Necesidad necesidad = crearNecesidad(
                10L, subcategoriaAlimentos, "Arroz", 50,
                TipoSolicitud.EXTRAORDINARIO, TipoEstadoSolicitud.PENDIENTE, TipoEstadoNecesidad.NO_CUBIERTA
        );

        PropuestaAsignacion propElegida = new PropuestaAsignacion(
                1L, donacion, necesidad, 0.9, "COMPATIBILIDAD_SEMANTICA", true, false, true, LocalDate.now()
        );
        PropuestaAsignacion otraPropuesta = new PropuestaAsignacion(
                2L, donacion, necesidad, 0.7, "PRIORIDAD-SUBATENDIDOS", true, false, true, LocalDate.now()
        );

        when(propuestaAsignacionRepository.findById(1L)).thenReturn(propElegida);
        when(propuestaAsignacionRepository.findByDonacion(1L)).thenReturn(List.of(propElegida, otraPropuesta));

        // Act
        service.asignarDonacionDePropuesta(1L);

        // Assert
        assertThat(propElegida.isAsignada()).isTrue();
        assertThat(propElegida.isVigente()).isFalse();
        assertThat(otraPropuesta.isVigente()).isFalse();
        assertThat(donacion.getEstadoActual()).isEqualTo(TipoEstadoDonacion.ASIGNADA);
        assertThat(necesidad.getTipoEstadoNecesidad()).isEqualTo(TipoEstadoNecesidad.CUBIERTA);
        verify(notificacionAsignacionService).notificarEntidad(donacion, entidadTest);
        verify(notificacionAsignacionService).notificarDonante(donacion, entidadTest);
    }
}
