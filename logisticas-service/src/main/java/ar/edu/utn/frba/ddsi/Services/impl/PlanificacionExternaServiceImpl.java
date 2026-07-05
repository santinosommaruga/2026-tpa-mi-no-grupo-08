package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.request.*;
import ar.edu.utn.frba.ddsi.Exceptions.ErrorAPIException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Services.PlanificacionExternaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class PlanificacionExternaServiceImpl implements PlanificacionExternaService {
    private final EntregaRepository entregaRepository;
    private final CamionRepository camionRepository;
    private final RestClient http;
    public PlanificacionExternaServiceImpl( @Value("${planificacion_url}") String URLBase, EntregaRepository entregaRepository, CamionRepository camionRepository) {
        this.entregaRepository = entregaRepository;
        this.camionRepository = camionRepository;
        this.http = RestClient.builder()
                .baseUrl(URLBase)
                .build();
    }

    @Value("${planificacion_uri}")
    private String URI_PLANIFICACION;
    @Value("${planificacion_callback}")
    private String LINK_CALLBACK;
    @Value("${deposito_direccion}")
    private String DEPOSITO_DIRECCION;
    @Value("${deposito_latitud}")
    private String DEPOSITO_LATITUD;
    @Value("${deposito_longitud}")
    private String DEPOSITO_LONGITUD;
    @Value("${tiempo_inicio}")
    private String TIEMPO_INICIO;
    @Value("${tiempo_fin}")
    private String TIEMPO_FIN;


    @Override
    public void planificarEntregas(List<Long> idsEntregas) {
        PlanificacionRutaRequest request = this.armarRequestPlanificacion(idsEntregas);
        http.post()
            .uri(uriBuilder ->
                    uriBuilder.path(URI_PLANIFICACION)
                    .queryParam("callbackUrl", LINK_CALLBACK)
                    .build())
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                (req, res) -> {
                    throw new ErrorAPIException("La API de Planificacion tuvo un error: " + res.getStatusCode());
                })
            .toBodilessEntity();
    }

    private PlanificacionRutaRequest armarRequestPlanificacion(List<Long> idsEntregas) {
        this.validarEntregas(idsEntregas);
        List<EntregaRequest> dataEntregas = this.armarDataEntregas(idsEntregas);
        List<CamionRequest> camiones = this.armarDataCamiones();
        DepositoRequest deposito = this.armarDataDeposito();
        VentanaTiempoRequest ventanaTiempo = this.armarVentanaTiempo();
        String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);
        return new PlanificacionRutaRequest(
                requestId,
                ventanaTiempo,
                deposito,
                dataEntregas,
                camiones
        );
    }

    private void validarEntregas(List<Long> idsEntregas) {
        if (idsEntregas == null || idsEntregas.isEmpty()) {
            throw new ErrorAPIException("La lista de IDs de entregas no puede estar vacía");
        }
    }
    private List<EntregaRequest> armarDataEntregas(List<Long> idsEntregas) {
        return idsEntregas.stream()
                .map(entregaRepository::findById)
                .map(entrega -> new EntregaRequest(
                        entrega.getCodigo(),
                        entrega.getEntidadBeneficiaria().getLatitud(),
                        entrega.getEntidadBeneficiaria().getLongitud(),
                        entrega.getEntidadBeneficiaria().getDireccion(),
                        (double) entrega.getDonacion().getPeso(),
                        entrega.getDonacion().getDimensiones().getVolumen()
                ))
                .toList();
    }
    private List<CamionRequest> armarDataCamiones() {
        return camionRepository.findAll().stream()
                .map(camion -> new CamionRequest(
                        camion.getPatente(), // Usamos la patente como su ID para el planificador
                        (double) camion.getCapacidadCarga(), // Capacidad Kg
                        (double) camion.getCapacidadVolumen() // Capacidad M3
                ))
                .toList();
    }
    private DepositoRequest armarDataDeposito() {
        return new DepositoRequest(
                Double.parseDouble(DEPOSITO_LATITUD),
                Double.parseDouble(DEPOSITO_LONGITUD),
                DEPOSITO_DIRECCION
        );
    }
    private VentanaTiempoRequest armarVentanaTiempo() {
        return new VentanaTiempoRequest(
                TIEMPO_INICIO,
                TIEMPO_FIN
        );
    }
}
