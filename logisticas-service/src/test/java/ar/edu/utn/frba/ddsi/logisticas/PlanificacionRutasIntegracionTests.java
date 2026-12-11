package ar.edu.utn.frba.ddsi.logisticas;

import ar.edu.utn.frba.ddsi.Clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.DTOs.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.DTOs.NotificacionRequest;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import ar.edu.utn.frba.ddsi.Repositories.spring.CamionRepositorySpringData;
import ar.edu.utn.frba.ddsi.Repositories.spring.EntregaRepositorySpringData;
import ar.edu.utn.frba.ddsi.Repositories.spring.RutaRepositorySpringData;
import ar.edu.utn.frba.ddsi.Services.PlanificacionExternaService;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.Services.UbicacionService;
import ar.edu.utn.frba.ddsi.Services.CamionService;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.config.DatosDePruebaFlujo5;
import ar.edu.utn.frba.ddsi.dto.UbicacionCamionMessage;
import ar.edu.utn.frba.ddsi.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Dimensiones;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import ar.edu.utn.frba.ddsi.DTOs.CrearEntregaRequest;
import ar.edu.utn.frba.ddsi.events.DonacionAsignadaListener;
import ar.edu.utn.frba.ddsi.models.entities.TipoContacto;
import ar.edu.utn.frba.ddsi.models.entities.Contacto;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;
import java.nio.charset.StandardCharsets;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.mongodb.uri=mongodb://localhost:27017/logisticas_test",
        "planificacion_base_url=https://api-ddsi-route-generator.dds.apps.disilab.ar",
        "planificacion_uri=/api/v1/plan-route",
        "planificacion_callback=https://wimp-exploit-germicide.ngrok-free.dev/logisticas-service/rutas/planificacion",
        "deposito_direccion=Av. Corrientes 1234, CABA",
        "deposito_latitud=-34.3556",
        "deposito_longitud=-58.42015",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "logistica.datos-prueba.habilitados=false",
        "planificacion_polling_habilitado=false"
})
public class PlanificacionRutasIntegracionTests {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mockMvc;
    private MockRestServiceServer mockServer;

    @Autowired
    private EntregaRepository entregaRepository;
    @Autowired
    private CamionRepository camionRepository;
    @Autowired
    private RutaRepository rutaRepository;
    @MockitoBean
    private DonacionesClient donacionesClient;
    @MockitoBean
    private NotificacionPublisher notificacionPublisher;
    @Autowired
    private PlanificacionExternaService planificacionExternaService;
    @Autowired
    private RutaService rutaService;
    @Autowired
    private UbicacionService ubicacionService;
    @Autowired
    private CamionService camionService;
    @Autowired
    private EntregaService entregaService;
    @Autowired
    private CamionRepositorySpringData camionRepositorySpringData;
    @Autowired
    private EntregaRepositorySpringData entregaRepositorySpringData;
    @Autowired
    private RutaRepositorySpringData rutaRepositorySpringData;
    @Autowired
    private MessageConverter jsonMessageConverter;
    @Autowired
    private DonacionAsignadaListener donacionAsignadaListener;

    @Value("${planificacion_uri}")
    private String uriPlanificacion;
    @Value("${planificacion_callback}")
    private String linkCallback;

    @BeforeEach
    public void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
        RestTemplate restTemplateIntercectable = new RestTemplate();
        this.mockServer = MockRestServiceServer.createServer(restTemplateIntercectable);
        RestClient restClientFicticio = RestClient.builder(restTemplateIntercectable)
                .baseUrl("https://api-ddsi-route-generator.dds.apps.disilab.ar")
                .build();
        ReflectionTestUtils.setField(planificacionExternaService, "http", restClientFicticio);
        // Se limpia la base de test (no la de desarrollo) antes de cada caso
        camionRepositorySpringData.deleteAll();
        entregaRepositorySpringData.deleteAll();
        rutaRepositorySpringData.deleteAll();
        Camion camion = new Camion();
        camion.setPatente("CAMION-CHICO");
        camion.setCapacidadCarga(1000.0);
        camion.setCapacidadVolumen(10.0);
        camion.setAltura(3.0);
        camionRepository.save(camion);
        Entrega entrega = new Entrega();
        entrega.setCodigo("DEL-001");
        entrega.setEstadoEntrega(EstadoEntrega.PENDIENTE);

        EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria(1L, "Calle Falsa 123", -34.5, -58.5 );
        Donacion donacion = new Donacion(1L, 50.0, new Dimensiones(0.5, 0.5, 0.4));
        entrega.setEntidadBeneficiaria(entidadBeneficiaria);
        entrega.setDonacion(donacion);

        entregaRepository.save(entrega);
    }

    @Test
    public void debeEnviarRequestCorrectaAlPlanificadorExterno() {
        String urlEsperada = "https://api-ddsi-route-generator.dds.apps.disilab.ar" + uriPlanificacion + "?callbackUrl=" + linkCallback;
        var accionesEsperadas = mockServer.expect(requestTo(urlEsperada));
        accionesEsperadas.andExpect(method(HttpMethod.POST));
        accionesEsperadas.andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE));
        accionesEsperadas.andExpect(jsonPath("$.warehouse.address").value("Av. Corrientes 1234, CABA"));
        accionesEsperadas.andExpect(jsonPath("$.trucks[0].truckId").value("CAMION-CHICO"));
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        LocalDate manana = LocalDate.now(zona).plusDays(1);
        accionesEsperadas.andExpect(jsonPath("$.timeWindow.start").value(manana.atTime(9, 0).atZone(zona).toInstant().toString()));
        accionesEsperadas.andExpect(jsonPath("$.timeWindow.end").value(manana.atTime(18, 0).atZone(zona).toInstant().toString()));
        accionesEsperadas.andRespond(withSuccess());
        assertDoesNotThrow(() -> planificacionExternaService.planificarEntregas(List.of(entregaRepository.findByCodigo("DEL-001").getId())));
        mockServer.verify();
    }

    @Test
    public void debeProcesarCallbackDelWebhookYAsignarRutas() throws Exception {
        String jsonCallback = """
        {
            "data": {
                "routes": [
                    {
                        "truckId": "CAMION-CHICO",
                        "assignedRouteId": "ROUTE-99A",
                        "totalDistanceKm": 12.5,
                        "totalDurationMins": 45,
                        "estimatedStartTime": "2026-07-06T09:00:00Z",
                        "estimatedEndTime": "2026-07-06T09:45:00Z",
                        "stops": [
                            {
                                "stopNumber": 1,
                                "deliveryCode": "DEL-001",
                                "estimatedArrivalTime": "2026-07-06T09:30:00Z"
                            }
                        ]
                    }
                ],
                "unassignedDeliveries": []
            },
            "event_id": "evt_test_123",
            "timestamp": "2026-07-05T10:35:45Z",
            "event_type": "routing.completed",
            "request_id": "REQ-TEST"
        }
        """;

        mockMvc.perform(post("/logisticas-service/rutas/planificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCallback))
                .andExpect(status().isOk());
        Entrega entregaActualizada = entregaRepository.findByCodigo("DEL-001");
        assertNotNull(entregaActualizada, "La entrega debería seguir existiendo en la memoria");
        // Planificar no es iniciar el recorrido: sigue PENDIENTE hasta que el chofer inicia la ruta
        assertEquals(EstadoEntrega.PENDIENTE, entregaActualizada.getEstadoEntrega());
        assertNotNull(entregaActualizada.getRutaId(), "Se le debió asignar la ruta");
        assertEquals("CAMION-CHICO", entregaActualizada.getPatenteCamion(), "Se le debió asignar el camión correspondiente");

        Ruta ruta = rutaRepository.findById(entregaActualizada.getRutaId());
        assertEquals(EstadoRuta.PLANIFICADA, ruta.getEstado());
        assertEquals("CAMION-CHICO", ruta.getPatenteCamion());
        assertEquals(1, ruta.getParadas().size());
        assertEquals(entregaActualizada.getId(), ruta.getParadas().get(0).getIdEntrega());

        // Si el planificador reintenta el mismo callback no se duplica la ruta
        mockMvc.perform(post("/logisticas-service/rutas/planificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCallback))
                .andExpect(status().isOk());
        assertEquals(1, rutaRepositorySpringData.count());
    }

    @Test
    public void alIniciarLaRutaLasEntregasPasanAEnTraslado() throws Exception {
        debeProcesarCallbackDelWebhookYAsignarRutas();
        String rutaId = entregaRepository.findByCodigo("DEL-001").getRutaId();

        mockMvc.perform(post("/logisticas-service/rutas/" + rutaId + "/inicio"))
                .andExpect(status().isOk());

        assertEquals(EstadoEntrega.EN_TRASLADO, entregaRepository.findByCodigo("DEL-001").getEstadoEntrega());
        assertEquals(EstadoRuta.EN_CURSO, rutaRepository.findById(rutaId).getEstado());
    }

    @Test
    public void unCallbackSinRutasNoEsErrorYLaEntregaQuedaParaLaProximaPlanificacion() throws Exception {
        String jsonCallback = """
        {
            "data": { "routes": [], "unassignedDeliveries": ["DEL-001"] },
            "event_id": "evt_test_456",
            "timestamp": "2026-07-05T10:35:45Z",
            "event_type": "routing.completed",
            "request_id": "REQ-TEST-2"
        }
        """;

        mockMvc.perform(post("/logisticas-service/rutas/planificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCallback))
                .andExpect(status().isOk());

        Entrega entrega = entregaRepository.findByCodigo("DEL-001");
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstadoEntrega());
        assertNull(entrega.getRutaId());
        assertEquals(1, entregaRepository.findPendientesSinRuta().size());
    }

    @Test
    public void confirmarLaEntregaGuardaFechaYFotosYTerminaLaRuta() throws Exception {
        alIniciarLaRutaLasEntregasPasanAEnTraslado();
        String id = entregaRepository.findByCodigo("DEL-001").getId();

        mockMvc.perform(post("/logisticas-service/entregas/" + id + "/entrega-completada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fotos\": [\"foto1.jpg\"]}"))
                .andExpect(status().isOk());

        Entrega entrega = entregaRepository.findById(id);
        assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstadoEntrega());
        assertNotNull(entrega.getFechaEntrega());
        assertEquals(List.of("foto1.jpg"), entrega.getFotos());
        // Era la única entrega de la ruta: el recorrido terminó
        assertEquals(EstadoRuta.FINALIZADA, rutaRepository.findById(entrega.getRutaId()).getEstado());
    }

    @Test
    public void noRecibidaPideMotivoYDespuesVuelveAlDeposito() throws Exception {
        alIniciarLaRutaLasEntregasPasanAEnTraslado();
        String id = entregaRepository.findByCodigo("DEL-001").getId();

        mockMvc.perform(post("/logisticas-service/entregas/" + id + "/no-recibida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/logisticas-service/entregas/" + id + "/no-recibida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"Tocamos timbre pero nadie respondió\"}"))
                .andExpect(status().isOk());
        Entrega noRecibida = entregaRepository.findById(id);
        assertEquals(EstadoEntrega.NO_RECIBIDA, noRecibida.getEstadoEntrega());
        assertEquals("Tocamos timbre pero nadie respondió", noRecibida.getMotivoNoEntrega());

        mockMvc.perform(post("/logisticas-service/entregas/" + id + "/vuelta-deposito"))
                .andExpect(status().isOk());
        Entrega enDeposito = entregaRepository.findById(id);
        assertEquals(EstadoEntrega.PENDIENTE, enDeposito.getEstadoEntrega());
        assertNull(enDeposito.getRutaId());
        assertEquals(1, entregaRepository.findPendientesSinRuta().size());
    }

    @Test
    public void cadaCambioDeEstadoSeLeInformaADonaciones() throws Exception {
        confirmarLaEntregaGuardaFechaYFotosYTerminaLaRuta();

        ArgumentCaptor<CambioEstadoDonacionRequest> cambios = ArgumentCaptor.forClass(CambioEstadoDonacionRequest.class);
        verify(donacionesClient, times(3)).cambiarEstado(eq(1L), cambios.capture());
        assertEquals(List.of("LISTA", "EN_CAMINO", "ENTREGADA"),
                cambios.getAllValues().stream().map(CambioEstadoDonacionRequest::estado).toList());
    }

    @Test
    public void siDonacionesNoRespondeLaEntregaIgualSeConfirma() throws Exception {
        doThrow(mock(FeignException.class)).when(donacionesClient).cambiarEstado(any(), any());

        confirmarLaEntregaGuardaFechaYFotosYTerminaLaRuta();
    }

    @Test
    public void seCreaUnaEntregaConLosDatosQueExponeDonaciones() throws Exception {
        String body = """
        {
            "idDonacion": 55,
            "peso": 12.5,
            "dimensiones": { "alto": 0.3, "ancho": 0.4, "profundidad": 0.3 },
            "idDonante": 7,
            "nombreDonante": "Ana",
            "idEntidadBeneficiaria": 3,
            "direccion": "Av. Siempre Viva 742",
            "latitud": -34.6,
            "longitud": -58.4
        }
        """;

        mockMvc.perform(post("/logisticas-service/entregas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.codigo").isNotEmpty());

        mockMvc.perform(post("/logisticas-service/entregas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/logisticas-service/entregas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("\"dimensiones\": { \"alto\": 0.3, \"ancho\": 0.4, \"profundidad\": 0.3 },", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void unaEntregaYaPlanificadaNoSePuedeModificarNiEliminar() throws Exception {
        debeProcesarCallbackDelWebhookYAsignarRutas();
        String id = entregaRepository.findByCodigo("DEL-001").getId();

        mockMvc.perform(delete("/logisticas-service/entregas/" + id))
                .andExpect(status().isConflict());
    }

    @Test
    public void gestionDeLaFlotaDeCamiones() throws Exception {
        String camion = """
        { "patente": "ab123cd", "capacidadVolumen": 20.0, "altura": 3.5, "capacidadCarga": 5000.0 }
        """;

        String respuesta = mockMvc.perform(post("/logisticas-service/camiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(camion))
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.patente").value("AB123CD"))
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        mockMvc.perform(post("/logisticas-service/camiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(camion))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/logisticas-service/camiones"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(2));

        mockMvc.perform(put("/logisticas-service/camiones/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(camion.replace("5000.0", "6000.0")))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.capacidadCarga").value(6000.0));

        mockMvc.perform(delete("/logisticas-service/camiones/" + id))
                .andExpect(status().isNoContent());
    }

    @Test
    public void noSePuedeEliminarUnCamionConUnaRutaPlanificada() throws Exception {
        debeProcesarCallbackDelWebhookYAsignarRutas();
        String id = camionRepository.findByPatente("CAMION-CHICO").getId();

        mockMvc.perform(delete("/logisticas-service/camiones/" + id))
                .andExpect(status().isConflict());
    }

    @Test
    public void laPlanificacionAutomaticaMandaLasEntregasPendientes() {
        String urlEsperada = "https://api-ddsi-route-generator.dds.apps.disilab.ar" + uriPlanificacion + "?callbackUrl=" + linkCallback;
        mockServer.expect(requestTo(urlEsperada))
                .andExpect(jsonPath("$.deliveries.length()").value(1))
                .andExpect(jsonPath("$.deliveries[0].deliveryCode").value("DEL-001"))
                .andRespond(withSuccess());

        rutaService.planificarPendientes();

        mockServer.verify();
    }

    @Test
    public void sinCamionesNoSePuedePlanificar() throws Exception {
        camionRepositorySpringData.deleteAll();

        mockMvc.perform(post("/logisticas-service/rutas/planificar"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void laUbicacionDelCamionSeGuardaEnSuRutaEnCurso() throws Exception {
        alIniciarLaRutaLasEntregasPasanAEnTraslado();
        String rutaId = entregaRepository.findByCodigo("DEL-001").getRutaId();

        ubicacionService.procesarNuevaUbicacion(new UbicacionCamionMessage("CAMION-CHICO", -34.60, -58.38));

        Ruta ruta = rutaRepository.findById(rutaId);
        assertEquals(-34.60, ruta.getPosicionActual().getLatitud());
        assertEquals(-58.38, ruta.getPosicionActual().getLongitud());
        assertNotNull(ruta.getUltimaActualizacion());
    }

    @Test
    public void unaUbicacionInvalidaOSinRutaEnCursoSeIgnora() throws Exception {
        debeProcesarCallbackDelWebhookYAsignarRutas();
        String rutaId = entregaRepository.findByCodigo("DEL-001").getRutaId();

        ubicacionService.procesarNuevaUbicacion(new UbicacionCamionMessage("CAMION-CHICO", -34.60, -58.38));
        ubicacionService.procesarNuevaUbicacion(new UbicacionCamionMessage("CAMION-CHICO", 200.0, -58.38));

        assertNull(rutaRepository.findById(rutaId).getPosicionActual());
    }

    @Test
    public void unaEntregaFallidaLesAvisaALosAdministradores() throws Exception {
        alIniciarLaRutaLasEntregasPasanAEnTraslado();
        String id = entregaRepository.findByCodigo("DEL-001").getId();

        mockMvc.perform(post("/logisticas-service/entregas/" + id + "/no-recibida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"La entidad estaba cerrada\"}"))
                .andExpect(status().isOk());

        verify(notificacionPublisher).publicar(argThat((NotificacionRequest request) ->
                "admin@donatrack.com".equals(request.destinatario())
                        && request.mensaje().contains("La entidad estaba cerrada")));
    }

    @Test
    public void laBaseNoAceptaDosCamionesConLaMismaPatente() {
        Camion repetido = new Camion(null, "CAMION-CHICO", 5.0, 2.0, 500.0, null);

        assertThrows(DuplicateKeyException.class, () -> camionRepositorySpringData.save(repetido));
    }

    private static final String DONACION_ASIGNADA = """
            {
                "idDonacion": 77, "peso": 12.5, "dimensiones": { "alto": 0.4, "ancho": 0.5, "profundidad": 0.6 },
                "idDonante": 5, "nombreDonante": "Panadería La Espiga",
                "contactosDonante": [ { "valor": "donante@mail.com", "tipo": "EMAIL", "preferido": true } ],
                "idEntidadBeneficiaria": 2, "direccion": "Av. San Martín 1820, San Martín", "latitud": -34.5789, "longitud": -58.532,
                "contactosEntidad": [ { "valor": "011-4755-5678", "tipo": "SMS", "preferido": false } ]
            }
            """;

    private CrearEntregaRequest leerComoLoLeeRabbit(String json) {
        MessageProperties propiedades = new MessageProperties();
        propiedades.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        propiedades.setHeader("__TypeId__", "ar.edu.utn.frba.ddsi.donaciones.dto.logistica.DonacionAsignadaEvent");
        propiedades.setInferredArgumentType(CrearEntregaRequest.class);
        return (CrearEntregaRequest) jsonMessageConverter.fromMessage(new Message(json.getBytes(StandardCharsets.UTF_8), propiedades));
    }

    private List<Entrega> entregasDeLaDonacion(Long idDonacion) {
        return entregaRepository.findAll().stream()
                .filter(e -> e.getDonacion() != null && idDonacion.equals(e.getDonacion().getId()))
                .toList();
    }

    @Test
    public void unaDonacionAsignadaQueLlegaPorRabbitQuedaPendienteParaPlanificar() {
        donacionAsignadaListener.onDonacionAsignada(leerComoLoLeeRabbit(DONACION_ASIGNADA));

        Entrega entrega = entregasDeLaDonacion(77L).get(0);
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstadoEntrega());
        assertNull(entrega.getRutaId());
        assertEquals(12.5, entrega.getDonacion().getPeso());
        assertEquals(0.6, entrega.getDonacion().getDimensiones().getProfundidad());
        assertEquals(5L, entrega.getDonacion().getDonante().getId());
        assertEquals(TipoContacto.EMAIL, entrega.getDonacion().getDonante().getContactos().get(0).getTipo());
        assertEquals(2L, entrega.getEntidadBeneficiaria().getId());
        assertEquals(-34.5789, entrega.getEntidadBeneficiaria().getLatitud());
        assertEquals(TipoContacto.SMS, entrega.getEntidadBeneficiaria().getContactos().get(0).getTipo());
        assertTrue(entregaRepository.findPendientesSinRuta().stream().anyMatch(e -> e.getId().equals(entrega.getId())));
    }

    @Test
    public void siLaMismaAsignacionLlegaDosVecesNoSeDuplicaLaEntrega() {
        CrearEntregaRequest evento = leerComoLoLeeRabbit(DONACION_ASIGNADA);

        donacionAsignadaListener.onDonacionAsignada(evento);
        donacionAsignadaListener.onDonacionAsignada(evento);

        assertEquals(1, entregasDeLaDonacion(77L).size());
    }


    private void asignarChofer(Long idChofer) {
        Camion camion = camionRepository.findByPatente("CAMION-CHICO");
        camion.setIdChofer(idChofer);
        camionRepository.save(camion);
    }

    @Test
    public void elChoferVeSuHojaDeRutaConLasParadasEnOrden() throws Exception {
        asignarChofer(7L);
        debeProcesarCallbackDelWebhookYAsignarRutas();

        mockMvc.perform(get("/logisticas-service/choferes/7/ruta"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.patenteCamion").value("CAMION-CHICO"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.estado").value("PLANIFICADA"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.posicionDeposito.latitud").value(-34.3556))
                .andExpect(MockMvcResultMatchers.jsonPath("$.paradas[0].codigoEntrega").value("DEL-001"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.paradas[0].estadoEntrega").value("PENDIENTE"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.paradas[0].direccion").value("Calle Falsa 123"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.paradas[0].latitud").value(-34.5));

        String rutaId = entregaRepository.findByCodigo("DEL-001").getRutaId();
        mockMvc.perform(post("/logisticas-service/rutas/" + rutaId + "/inicio"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/logisticas-service/choferes/7/ruta"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.estado").value("EN_CURSO"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.paradas[0].estadoEntrega").value("EN_TRASLADO"));
    }

    @Test
    public void unChoferSinCamionOSinRutaRecibe404() throws Exception {
        mockMvc.perform(get("/logisticas-service/choferes/99/ruta"))
                .andExpect(status().isNotFound());

        asignarChofer(8L);
        mockMvc.perform(get("/logisticas-service/choferes/8/ruta"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void unChoferNoPuedeManejarDosCamiones() throws Exception {
        asignarChofer(7L);

        mockMvc.perform(post("/logisticas-service/camiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"patente\": \"AC456EF\", \"capacidadVolumen\": 20.0, \"altura\": 3.0, \"capacidadCarga\": 4000.0, \"idChofer\": 7 }"))
                .andExpect(status().isConflict());
    }

    @Test
    public void alIniciarElRecorridoSeAvisaConElLinkAlMapaDeLaRuta() throws Exception {
        Entrega entrega = entregaRepository.findByCodigo("DEL-001");
        entrega.getEntidadBeneficiaria().setContactos(List.of(new Contacto("comedor@mail.com", TipoContacto.EMAIL, true)));
        entregaRepository.save(entrega);

        alIniciarLaRutaLasEntregasPasanAEnTraslado();

        String rutaId = entregaRepository.findByCodigo("DEL-001").getRutaId();
        verify(notificacionPublisher).publicar(argThat((NotificacionRequest request) ->
                "comedor@mail.com".equals(request.destinatario())
                        && request.mensaje().contains("http://localhost:8081/mapa/" + rutaId)));
    }

    @Test
    public void laNotificacionSalePorRabbitConElFormatoQueEsperaNotificaciones() throws Exception {
        alIniciarElRecorridoSeAvisaConElLinkAlMapaDeLaRuta();

        ArgumentCaptor<NotificacionRequest> captor = ArgumentCaptor.forClass(NotificacionRequest.class);
        verify(notificacionPublisher).publicar(captor.capture());
        Message mensaje = jsonMessageConverter.toMessage(captor.getValue(), new MessageProperties());
        String json = new String(mensaje.getBody(), StandardCharsets.UTF_8);

        assertTrue(json.contains("\"medio\":\"EMAIL\""));
        assertTrue(json.contains("\"tipo\":\"GENERICO\""));
        assertFalse(json.contains("medioNotificacion"));
    }

    @Test
    public void losDatosDePruebaDelFlujo5SeCarganUnaSolaVez() throws Exception {
        camionRepositorySpringData.deleteAll();
        entregaRepositorySpringData.deleteAll();
        DatosDePruebaFlujo5 datosDePrueba = new DatosDePruebaFlujo5(camionService, entregaService,
                "entidad@example.com", "donante@example.com");

        datosDePrueba.run(null);
        datosDePrueba.run(null);

        assertEquals(1, camionRepositorySpringData.count());
        assertEquals(900L, camionRepository.findByPatente("AB123CD").getIdChofer());
        List<Entrega> entregas = entregaRepositorySpringData.findAll();
        assertEquals(3, entregas.size());
        assertTrue(entregas.stream().allMatch(e -> e.getEstadoEntrega() == EstadoEntrega.PENDIENTE && e.getRutaId() == null));
        assertTrue(entregaRepository.existeParaDonacion(501L));
        assertTrue(entregaRepository.existeParaDonacion(502L));
        assertTrue(entregaRepository.existeParaDonacion(503L));
        Entrega primera = entregas.get(0);
        assertEquals("entidad@example.com", primera.getEntidadBeneficiaria().getContactos().get(0).getValor());
        assertEquals("donante@example.com", primera.getDonacion().getDonante().getContactos().get(0).getValor());
    }
}