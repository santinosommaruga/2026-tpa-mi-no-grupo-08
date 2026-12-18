package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.ParadaCalculadaResponse;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.RutaCalculadaResponse;
import ar.edu.utn.frba.ddsi.Exceptions.CamionInexistenteException;
import ar.edu.utn.frba.ddsi.Exceptions.ErrorAPIException;
import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.Exceptions.ParadaInexistenteException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.NotificacionLogisticaService;
import ar.edu.utn.frba.ddsi.Services.PlanificacionExternaService;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.Services.TrazabilidadDonacionService;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Parada;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import ar.edu.utn.frba.ddsi.observabilidad.MetricasLogistica;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

@Service
public class RutaServiceImpl implements RutaService {
    private static final Logger LOGGER = LoggerFactory.getLogger(RutaServiceImpl.class);

    private final CamionRepository camionRepository;
    private final EntregaRepository entregaRepository;
    private final RutaRepository rutaRepository;
    private final PlanificacionExternaService planificacionExternaService;
    private final NotificacionLogisticaService notificacionService;
    private final TrazabilidadDonacionService trazabilidad;
    private final MetricasLogistica metricas;
    private final int planificacionCantMax;
    private final String depositoDireccion;
    private final ZoneId zona;

    public RutaServiceImpl(PlanificacionExternaService planificacionExternaService,
                           RutaRepository rutaRepository,
                           CamionRepository camionRepository,
                           EntregaRepository entregaRepository,
                           NotificacionLogisticaService notificacionService,
                           TrazabilidadDonacionService trazabilidad,
                           MetricasLogistica metricas,
                           @Value("${planificacion_max_lote}") int planificacionCantMax,
                           @Value("${deposito_direccion}") String depositoDireccion,
                           @Value("${jornada_zona}") String zona) {
        this.planificacionExternaService = planificacionExternaService;
        this.rutaRepository = rutaRepository;
        this.camionRepository = camionRepository;
        this.entregaRepository = entregaRepository;
        this.notificacionService = notificacionService;
        this.trazabilidad = trazabilidad;
        this.metricas = metricas;
        this.planificacionCantMax = planificacionCantMax;
        this.depositoDireccion = depositoDireccion;
        this.zona = ZoneId.of(zona);
    }

    @Override
    public List<Ruta> traerRutas() {
        return rutaRepository.findAll();
    }

    @Override
    public Ruta traerRuta(String id) {
        return rutaRepository.findById(id);
    }

    @Override
    public void eliminarRuta(String id) {
        Ruta ruta = rutaRepository.findById(id);
        if (ruta.getEstado() != EstadoRuta.PLANIFICADA) {
            throw new EstadoInvalidoException("Solo se puede eliminar una ruta PLANIFICADA");
        }
        entregaRepository.findByRutaId(id).forEach(entrega -> {
            entrega.desasignarRuta();
            entregaRepository.save(entrega);
        });
        rutaRepository.delete(id);
    }

    @Override
    public void iniciarRuta(String id) {
        Ruta ruta = rutaRepository.findById(id);
        ruta.iniciar();
        ruta.setFecha(LocalDate.now(zona));   // sale hoy, aunque la hayan planificado para otro día
        rutaRepository.save(ruta);
        entregaRepository.findByRutaId(id).forEach(entrega -> {
            entrega.iniciarTraslado();
            entregaRepository.save(entrega);
            trazabilidad.enCamino(entrega);
            notificacionService.notificarInicioRuta(entrega);
        });
    }

    // Callback del planificador externo
    @Override
    public void planificar(PlanificacionRutaResponse response) {
        this.validarResponse(response);
        response.data().rutas().forEach(ruta -> this.registrarRuta(response.planificacionID(), ruta));
        this.registrarEntregasNoAsignadas(response);
    }

    // Manda a planificar todo lo que está PENDIENTE y sin ruta
    @Scheduled(cron = "${planificacion_cron}", zone = "${jornada_zona}")
    @Override
    public void planificarPendientes() {
        this.planificarPendientesAhora();
    }

    @Override
    public int planificarPendientesAhora() {
        List<String> ids = entregaRepository.findPendientesSinRuta().stream().map(Entrega::getId).toList();
        if (ids.isEmpty()) {
            LOGGER.info("No hay entregas pendientes para planificar");
            return 0;
        }
        this.planificarPorLotes(ids);
        return ids.size();
    }

    @Override
    public void planificarPorLotes(List<String> idsEntregasTotales) {
        for (int index = 0; index < idsEntregasTotales.size(); index += planificacionCantMax) {
            List<String> loteIds = idsEntregasTotales.subList(index, Math.min(index + planificacionCantMax, idsEntregasTotales.size()));
            planificacionExternaService.planificarEntregas(loteIds);
        }
    }

    private void validarResponse(PlanificacionRutaResponse response) {
        if(response == null) throw new ErrorAPIException("La respuesta de la API de Planificacion vino siendo null");
        if(response.data() == null) throw new ErrorAPIException("La data de la respuesta de la API de Planificacion vino siendo null");
        if(response.data().rutas() == null) throw new ErrorAPIException("Las rutas de la respuesta de la API de Planificacion vino siendo null");
    }

    private void registrarRuta(String idPlanificacion, RutaCalculadaResponse rutaCalculada) {
        if (rutaRepository.existe(idPlanificacion, rutaCalculada.idRutaAsignada())) {
            LOGGER.info("La ruta {} de la planificación {} ya estaba registrada", rutaCalculada.idRutaAsignada(), idPlanificacion);
            return;
        }
        Camion camion = camionRepository.findByPatente(rutaCalculada.idCamion());
        if (camion == null) throw new CamionInexistenteException("El camión con patente " + rutaCalculada.idCamion() + " no existe");

        Ruta ruta = new Ruta();
        ruta.setIdPlanificacion(idPlanificacion);
        ruta.setIdRutaExterna(rutaCalculada.idRutaAsignada());
        ruta.setPatenteCamion(camion.getPatente());
        ruta.setFecha(fechaDeLaRuta(rutaCalculada.horaInicioEstimada()));
        ruta.setEstado(EstadoRuta.PLANIFICADA);
        ruta.setOrigen(depositoDireccion);
        ruta.setDistanciaTotalKm(rutaCalculada.distanciaTotalKm());
        ruta.setDuracionTotalMins(rutaCalculada.duracionTotalMins());
        ruta.setHoraInicioEstimada(rutaCalculada.horaInicioEstimada());
        ruta.setHoraFinEstimada(rutaCalculada.horaFinEstimada());
        ruta = rutaRepository.save(ruta);

        List<ParadaCalculadaResponse> paradas = rutaCalculada.paradas() == null ? List.of() : rutaCalculada.paradas();
        for (ParadaCalculadaResponse parada : paradas.stream()
                .sorted(Comparator.comparing(ParadaCalculadaResponse::numeroParada)).toList()) {
            Entrega entrega = entregaRepository.findByCodigo(parada.codigoEntrega());
            if (entrega == null) throw new ParadaInexistenteException("No existe la entrega con código " + parada.codigoEntrega());
            entrega.asignarRuta(ruta.getId(), camion.getPatente());
            entregaRepository.save(entrega);
            trazabilidad.listaParaEntregar(entrega);
            ruta.getParadas().add(new Parada(parada.numeroParada(), parada.codigoEntrega(), entrega.getId(), parada.horaLlegadaEstimada()));
        }
        rutaRepository.save(ruta);
    }

    private void registrarEntregasNoAsignadas(PlanificacionRutaResponse response) {
        List<String> codigos = response.data().codigosNoAsignados();
        if (codigos == null || codigos.isEmpty()) return;
        LOGGER.warn("La planificación {} dejó {} entregas sin asignar: {}", response.planificacionID(), codigos.size(), codigos);
        metricas.entregasSinAsignar(codigos.size());
    }

    private LocalDate fechaDeLaRuta(String horaInicioEstimada) {
        try {
            return OffsetDateTime.parse(horaInicioEstimada).atZoneSameInstant(zona).toLocalDate();
        } catch (DateTimeParseException | NullPointerException e) {
            return LocalDate.now(zona).plusDays(1);
        }
    }
}
