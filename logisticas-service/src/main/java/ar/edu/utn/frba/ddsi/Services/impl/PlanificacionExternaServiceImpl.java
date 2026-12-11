package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.request.*;
import ar.edu.utn.frba.ddsi.Exceptions.ErrorAPIException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.PlanificacionExternaService;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.EstadoPlanificacionResponse;
import ar.edu.utn.frba.ddsi.Repositories.spring.SolicitudPlanificacionRepositorySpringData;
import ar.edu.utn.frba.ddsi.models.entities.Planificacion.SolicitudPlanificacion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

//Este seria nuestro "ADAPTER"
@Service
public class PlanificacionExternaServiceImpl implements PlanificacionExternaService {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(PlanificacionExternaServiceImpl.class);
    private final EntregaRepository entregaRepository;
    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;
    private final RestClient http;
    private final SolicitudPlanificacionRepositorySpringData solicitudes;
    public PlanificacionExternaServiceImpl( @Value("${planificacion_url}") String URLBase, EntregaRepository entregaRepository, CamionRepository camionRepository, RestClient.Builder restClientBuilder,
                                           SolicitudPlanificacionRepositorySpringData solicitudes, RutaRepository rutaRepository) {
        this.solicitudes = solicitudes;
        this.entregaRepository = entregaRepository;
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
        this.http = restClientBuilder
                .baseUrl(URLBase)
                .build();
    }

    @Value("${planificacion_uri}")
    private String URI_PLANIFICACION;
    // apiKey del grupo (POST /api/v1/groups). Va en el .env, nunca en el repo
    @Value("${planificacion_api_key:}")
    private String API_KEY;

    @Value("${planificacion_callback}")
    private String LINK_CALLBACK;
    @Value("${deposito_direccion}")
    private String DEPOSITO_DIRECCION;
    @Value("${deposito_latitud}")
    private String DEPOSITO_LATITUD;
    @Value("${deposito_longitud}")
    private String DEPOSITO_LONGITUD;
    @Value("${jornada_hora_inicio}")
    private String JORNADA_HORA_INICIO;
    @Value("${jornada_hora_fin}")
    private String JORNADA_HORA_FIN;
    @Value("${jornada_zona}")
    private String JORNADA_ZONA;


    @Override
    public void planificarEntregas(List<String> idsEntregas) {
        PlanificacionRutaRequest request = this.armarRequestPlanificacion(idsEntregas);
        if (API_KEY == null || API_KEY.isBlank()) {
            LOGGER.warn("Falta PLANIFICACION_API_KEY: el planificador va a rechazar el pedido (401)");
        }
        // Se guarda antes de enviar: el callback puede llegar antes de que termine el POST,
        // y si el callback no llega nunca, el polling consulta este pedido
        SolicitudPlanificacion solicitud = solicitudes.save(new SolicitudPlanificacion(request.planificacionId(), idsEntregas.size()));
        try {
            http.post()
                .uri(uriBuilder ->
                        uriBuilder.path(URI_PLANIFICACION)
                        .queryParam("callbackUrl", LINK_CALLBACK)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> { if (API_KEY != null && !API_KEY.isBlank()) h.setBearerAuth(API_KEY); })
                .body(request)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                    (req, res) -> {
                        throw new ErrorAPIException("La API de Planificacion tuvo un error: " + res.getStatusCode());
                    })
                .toBodilessEntity();
            LOGGER.info("Planificación {} pedida al planificador externo ({} entregas)", request.planificacionId(), idsEntregas.size());
        } catch (RuntimeException e) {
            solicitud.resolver(SolicitudPlanificacion.FALLIDA, e.getMessage());
            solicitudes.save(solicitud);
            if (e instanceof ErrorAPIException) throw e;
            // API caída, timeout o respuesta ilegible
            throw new ErrorAPIException("No se pudo contactar a la API de Planificacion: " + e.getMessage());
        }
    }

    @Override
    public EstadoPlanificacionResponse consultarEstado(String idPlanificacion) {
        try {
            return http.get()
                    .uri(URI_PLANIFICACION + "/{id}", idPlanificacion)
                    .headers(h -> { if (API_KEY != null && !API_KEY.isBlank()) h.setBearerAuth(API_KEY); })
                    .retrieve()
                    .body(EstadoPlanificacionResponse.class);
        } catch (RestClientException e) {
            throw new ErrorAPIException("No se pudo consultar la planificación " + idPlanificacion + ": " + e.getMessage());
        }
    }

    private PlanificacionRutaRequest armarRequestPlanificacion(List<String> idsEntregas) {
        this.validarEntregas(idsEntregas);
        List<EntregaRequest> dataEntregas = this.armarDataEntregas(idsEntregas);
        List<CamionRequest> camiones = this.armarDataCamiones();
        DepositoRequest deposito = this.armarDataDeposito();
        VentanaTiempoRequest ventanaTiempo = this.armarVentanaTiempo();
        // UUID completo: la API lo exige para consultar el estado (GET /plan-route/{id})
        String requestId = java.util.UUID.randomUUID().toString();
        return new PlanificacionRutaRequest(
                requestId,
                ventanaTiempo,
                deposito,
                dataEntregas,
                camiones
        );
    }

    private void validarEntregas(List<String> idsEntregas) {
        if (idsEntregas == null || idsEntregas.isEmpty()) {
            throw new IllegalArgumentException("La lista de IDs de entregas no puede estar vacía");
        }
    }
    private List<EntregaRequest> armarDataEntregas(List<String> idsEntregas) {
        return idsEntregas.stream()
                .map(entregaRepository::findById)
                .peek(this::validarDatosParaPlanificar)
                .map(entrega -> new EntregaRequest(
                        entrega.getCodigo(),
                        entrega.getEntidadBeneficiaria().getLatitud(),
                        entrega.getEntidadBeneficiaria().getLongitud(),
                        entrega.getEntidadBeneficiaria().getDireccion(),
                        entrega.getDonacion().getPeso(),
                        entrega.getDonacion().getDimensiones().getVolumen()
                ))
                .toList();
    }
    private void validarDatosParaPlanificar(Entrega entrega) {
        if (entrega.getEstadoEntrega() != EstadoEntrega.PENDIENTE || entrega.getRutaId() != null) {
            throw new IllegalArgumentException("La entrega " + entrega.getId() + " no está pendiente de planificación");
        }
        if (entrega.getCodigo() == null || entrega.getEntidadBeneficiaria() == null || entrega.getDonacion() == null
                || entrega.getDonacion().getPeso() == null || entrega.getDonacion().getDimensiones() == null) {
            throw new IllegalArgumentException("La entrega " + entrega.getId()
                    + " no tiene código, entidad beneficiaria o datos de la donación para planificar");
        }
    }

    private List<CamionRequest> armarDataCamiones() {
        List<CamionRequest> camiones = camionRepository.findAll().stream()
                .filter(camion -> camion.getCapacidadCarga() != null && camion.getCapacidadVolumen() != null)
                // Un camión con una ruta planificada o en curso no recibe otra: el chofer ve una sola hoja de ruta
                .filter(camion -> rutaRepository.findActualPorPatente(camion.getPatente()).isEmpty())
                .map(camion -> new CamionRequest(
                        camion.getPatente(), // Usamos la patente como su ID para el planificador
                        camion.getCapacidadCarga(), // Capacidad Kg
                        camion.getCapacidadVolumen() // Capacidad M3
                ))
                .toList();
        if (camiones.isEmpty()) {
            throw new IllegalArgumentException("No hay camiones libres para planificar: todos tienen una ruta planificada o en curso");
        }
        return camiones;
    }
    private DepositoRequest armarDataDeposito() {
        return new DepositoRequest(
                Double.parseDouble(DEPOSITO_LATITUD),
                Double.parseDouble(DEPOSITO_LONGITUD),
                DEPOSITO_DIRECCION
        );
    }
    private VentanaTiempoRequest armarVentanaTiempo() {
        ZoneId zona = ZoneId.of(JORNADA_ZONA);
        LocalDate manana = LocalDate.now(zona).plusDays(1);
        return new VentanaTiempoRequest(
                manana.atTime(LocalTime.parse(JORNADA_HORA_INICIO)).atZone(zona).toInstant().toString(),
                manana.atTime(LocalTime.parse(JORNADA_HORA_FIN)).atZone(zona).toInstant().toString()
        );
    }
}
