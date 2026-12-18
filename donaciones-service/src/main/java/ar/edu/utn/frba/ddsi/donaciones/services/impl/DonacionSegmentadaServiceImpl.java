package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.DonacionPendienteAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaCruce;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestasDashboardResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.ColeccionDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DimensionesDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Dimensiones;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.SegmentadorDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.AlgoritmoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import ar.edu.utn.frba.ddsi.donaciones.dto.logistica.DonacionAsignadaEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import java.util.stream.Collectors;

@Service
public class DonacionSegmentadaServiceImpl implements DonacionSegmentadaService {

    private static final Logger log = LoggerFactory.getLogger(DonacionSegmentadaServiceImpl.class);

    private final DonanteService donanteService;
    private final SubcategoriaService subcategoriaService;
    private final DonacionService donacionService;
    private final SegmentadorDonaciones segmentadorDonaciones;
    private final ItemDonacionService itemDonacionService;
    private final BienService bienService;
    private final DonacionSegmentadaRepository donacionSegmentadaRepository;
    private final NecesidadRepository necesidadRepository;
    private final PropuestaAsignacionRepository propuestaAsignacionRepository;
    private final List<AlgoritmoMatchmaking> algoritmosMatchmaking;
    private final NotificacionAsignacionService notificacionAsignacionService;
    private final ApplicationEventPublisher eventPublisher;

    private String mensaje_donacion = "La donacion segmentada se encuentra en deposito";

    public DonacionSegmentadaServiceImpl(@Lazy DonanteService donanteService,
                                         SubcategoriaService subcategoriaService,
                                         DonacionService donacionService,
                                         SegmentadorDonaciones segmentadorDonaciones,
                                         ItemDonacionService itemDonacionService,
                                         @Lazy BienService bienService,
                                         DonacionSegmentadaRepository donacionSegmentadaRepository,
                                         NecesidadRepository necesidadRepository,
                                         PropuestaAsignacionRepository propuestaAsignacionRepository,
                                         List<AlgoritmoMatchmaking> algoritmosMatchmaking,
                                         NotificacionAsignacionService notificacionAsignacionService,
                                         ApplicationEventPublisher eventPublisher) {
        this.donanteService = donanteService;
        this.subcategoriaService = subcategoriaService;
        this.donacionService = donacionService;
        this.segmentadorDonaciones = segmentadorDonaciones;
        this.itemDonacionService = itemDonacionService;
        this.bienService = bienService;
        this.donacionSegmentadaRepository = donacionSegmentadaRepository;
        this.necesidadRepository = necesidadRepository;
        this.propuestaAsignacionRepository = propuestaAsignacionRepository;
        this.algoritmosMatchmaking = algoritmosMatchmaking;
        this.notificacionAsignacionService = notificacionAsignacionService;
        this.eventPublisher = eventPublisher;
    }

    private TipoEstadoDonacion getEstado(String estado) {
        return EnumHandler.getEnumValueOrThrow(TipoEstadoDonacion.class, estado);
    }

    private Unidad getUnidad(String unidad) {
        return EnumHandler.getEnumValueOrThrow(Unidad.class, unidad);
    }

    private void validateRequest(DonacionSegmentadaRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.idSubcategoria() == null) throw new BusinessException("La subcategoria de la donacion segmentada no debe ser nula");
        if(request.idDonacion() == null) throw new BusinessException("La donacion de la donacion segmentada no debe ser nula");
        if(request.idDonante() == null) throw new BusinessException("El donante de la donacion segmentada no debe ser nulo");
        if(request.unidad() == null) throw new BusinessException("La unidad de la donacion segmentada no debe ser nula");
        if(request.cantidad() == null || request.cantidad() <= 0) throw new BusinessException("La cantidad de la donacion segmentada debe ser mayor a cero");
        if(request.itemsADonar() == null || request.itemsADonar().isEmpty()) throw new BusinessException("Debe incluir al menos un ItemDonacion");
        if(request.peso() != null && request.peso() <= 0) throw new BusinessException("El peso de la donacion segmentada debe ser mayor a cero");
        if(request.dimensiones() != null) validateDimensiones(request.dimensiones());
    }
    private void validateDimensiones(DimensionesDTO dimensiones) {
        if(dimensiones.alto() == null || dimensiones.alto() <= 0) throw new BusinessException("El alto de la donacion segmentada debe ser mayor a cero");
        if(dimensiones.ancho() == null || dimensiones.ancho() <= 0) throw new BusinessException("El ancho de la donacion segmentada debe ser mayor a cero");
        if(dimensiones.profundidad() == null || dimensiones.profundidad() <= 0) throw new BusinessException("La profundidad de la donacion segmentada debe ser mayor a cero");
    }

    private void validateRequest(CambioEstadoDonacionSegmentadaRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.estado() == null || request.estado().isEmpty()) throw new BusinessException("El estado no puede estar vacio");
        if(request.descripcionEstado() == null || request.descripcionEstado().isEmpty()) throw new BusinessException("La descripcion del estado no puede estar vacio");
    }

    private void validateRequest(CambioEstadoEntregaDonacionSegmentadaRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.estado() == null || request.estado().isEmpty()) throw new BusinessException("El estado no puede estar vacio");
        if(request.descripcionEstado() == null || request.descripcionEstado().isEmpty()) throw new BusinessException("La descripcion del estado no puede estar vacio");
    }

    @Override
    public DonacionSegmentada getDonacionSegmentada(Long idDonacionSegmentada) {
        DonacionSegmentada donacion = donacionSegmentadaRepository.findByID(idDonacionSegmentada);
        if(donacion == null) throw new ResourceNotFoundException("La donacion segmentada con id " + idDonacionSegmentada + " no se encuentra en el repositorio");
        return donacion;
    }

    @Override
    public DonacionSegmentada getDonacionSegmentada(DonacionSegmentadaRequest request) {
        DonacionSegmentadaResponse response = this.findOrCreate(request);
        return donacionSegmentadaRepository.findByID(response.idDonacionSegmentada());
    }

    @Override
    public DonacionSegmentadaResponse create(DonacionSegmentadaRequest request) {
        validateRequest(request);
        Donacion donacion = donacionService.getDonacion(request.idDonacion());
        Donante donante = donanteService.getDonante(request.idDonante());
        Subcategoria subcategoria = subcategoriaService.getSubcategoria(request.idSubcategoria());
        Unidad unidad = this.getUnidad(request.unidad());

        List<ItemDonacion> items = itemDonacionService.getOrCreateList(request.itemsADonar());

        LocalDate fechaRegistro = LocalDate.now();
        TipoEstadoDonacion estadoInicial = TipoEstadoDonacion.EN_DEPOSITO;

        DonacionSegmentada donacionSegmentada = new DonacionSegmentada(
                null,
                donacion,
                items,
                subcategoria,
                donante,
                estadoInicial,
                unidad,
                request.cantidad(),
                request.peso(),
                this.toDimensiones(request.dimensiones()),
                fechaRegistro,
                new Stack<>(),
                new Stack<>()
        );

        donacionSegmentada = donacionSegmentadaRepository.save(donacionSegmentada);

        LocalDateTime timestamp = LocalDateTime.now();
        EstadoDonacionSegmentada estadoDonacionSegmentada = new EstadoDonacionSegmentada(
                null,
                donacionSegmentada.getId(),
                estadoInicial,
                timestamp,
                mensaje_donacion
        );
        donacionSegmentada.agregarEstado(estadoDonacionSegmentada);
        donacionSegmentada = donacionSegmentadaRepository.save(donacionSegmentada);

        return toResponse(donacionSegmentada);
    }

    @Override
    @Async
    @Transactional
    public void segmentarDonacionAsync(Long idDonacion) {
        try {
            Donacion donacion = donacionService.getDonacion(idDonacion);
            segmentadorDonaciones.segmentarDonacion(donacion)
                    .forEach(donacionSegmentadaRepository::save);
        } catch (RuntimeException exception) {
            log.error("Error al segmentar la donación {}", idDonacion, exception);
            throw exception;
        }
    }

    @Override
    public ColeccionDonacionSegmentadaResponse findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        List<DonacionSegmentadaResponse> donacionesSegmentadas = donacionSegmentadaRepository.findAll(fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new ColeccionDonacionSegmentadaResponse(fechaInicio, fechaFin, donacionesSegmentadas);
    }

    @Override
    public DonacionSegmentadaResponse findByID(Long idDonacionSegmentada) {
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        return toResponse(donacionSegmentada);
    }

    @Override
    public DonacionSegmentadaResponse findOrCreate(DonacionSegmentadaRequest request) {
        if (request == null) return null;
        if (request.idDonacionSegmentada() == null) {
            return create(request);
        }
        DonacionSegmentada donacion = donacionSegmentadaRepository.findByID(request.idDonacionSegmentada());
        return donacion != null ? toResponse(donacion) : create(request);
    }

    @Override
    public DonacionesSegmentadasSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        TipoEstadoDonacion estadoDonacion = this.getEstado(estado);
        List<DonacionSegmentadaResponse> solicitudes = donacionSegmentadaRepository.findByEstado(estadoDonacion, fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonacionesSegmentadasSegunEstadoResponse(
                estadoDonacion.name(),
                fechaInicio,
                fechaFin,
                solicitudes
        );
    }

    @Override
    public DonacionesSegmentadasSegunEstadoEntregaResponse findByEstadoEntrega(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        TipoEstadoDonacion estadoDonacion = this.getEstado(estado);
        List<DonacionSegmentadaResponse> solicitudes = donacionSegmentadaRepository.findByEstadoEntrega(estadoDonacion, fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonacionesSegmentadasSegunEstadoEntregaResponse(
                estadoDonacion.name(),
                fechaInicio,
                fechaFin,
                solicitudes
        );
    }

    @Override
    public DonacionesSegmentadasSegunDonacionResponse findByDonacion(Long idDonacion) {
        Donacion donacion = donacionService.getDonacion(idDonacion);
        List<DonacionSegmentadaResponse> donaciones = donacionSegmentadaRepository.findByDonacion(donacion.getId())
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonacionesSegmentadasSegunDonacionResponse(
                donacion.getId(),
                donaciones
        );
    }

    @Override
    public DonacionesSegmentadasSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        Subcategoria subcategoria = subcategoriaService.getSubcategoria(idSubcategoria);
        List<DonacionSegmentadaResponse> donaciones = donacionSegmentadaRepository.findBySubcategoria(subcategoria.getId(), fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonacionesSegmentadasSegunSubcategoriaResponse(
                subcategoria.getId(),
                subcategoria.getNombre(),
                fechaInicio,
                fechaFin,
                donaciones
        );
    }

    @Override
    public DonacionesSegmentadasSegunDonanteResponse findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        Donante donante = donanteService.getDonante(idDonante);
        List<DonacionSegmentadaResponse> donaciones = donacionSegmentadaRepository.findByDonante(donante.getId(), fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonacionesSegmentadasSegunDonanteResponse(
                donante.getId(),
                fechaInicio,
                fechaFin,
                donaciones
        );
    }

    @Override
    public DonacionesSegmentadasSegunBienResponse findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        Bien bien = bienService.getBien(idBien);
        List<DonacionSegmentadaResponse> donaciones = donacionSegmentadaRepository.findByBien(bien.getId(), fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonacionesSegmentadasSegunBienResponse(
                bien.getId(),
                fechaInicio,
                fechaFin,
                donaciones
        );
    }

    @Override
    @Transactional
    public CambioEstadoDonacionSegmentadaResponse cambioEstadoDonacionSegmentada(Long idDonacionSegmentada, CambioEstadoDonacionSegmentadaRequest request) {
        this.validateRequest(request);
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        TipoEstadoDonacion proximoEstado = this.getEstado(request.estado());
        if (!donacionSegmentada.getEstadoActual().equals(proximoEstado) && !donacionSegmentada.getEstadoActual().puedeTransicionarA(proximoEstado)) {
            throw new ConflictException("No se puede transicionar del estado " + donacionSegmentada.getEstadoActual() + " al estado " + proximoEstado);
        }
        LocalDateTime timestamp = LocalDateTime.now();
        EstadoDonacionSegmentada nuevoEstado = new EstadoDonacionSegmentada(null, donacionSegmentada.getId(), proximoEstado, timestamp, request.descripcionEstado());
        TipoEstadoDonacion estadoAnterior = donacionSegmentada.getEstadoActual();
        donacionSegmentada.setEstadoActual(proximoEstado);
        donacionSegmentada.agregarEstado(nuevoEstado);
        donacionSegmentadaRepository.save(donacionSegmentada);

        // Al confirmarse la entrega se suma lo recibido a la cobertura de la necesidad
        if (proximoEstado == TipoEstadoDonacion.ENTREGADA && estadoAnterior != TipoEstadoDonacion.ENTREGADA) {
            actualizarCoberturaDeNecesidad(donacionSegmentada);
        }

        if (proximoEstado == TipoEstadoDonacion.ENTREGA_FALLIDA && estadoAnterior != TipoEstadoDonacion.ENTREGA_FALLIDA) {
            liberarNecesidadDeEntregaFallida(donacionSegmentada);
        }

        return new CambioEstadoDonacionSegmentadaResponse(
            nuevoEstado.getId(),
            donacionSegmentada.getId(),
            donacionSegmentada.getDonacion().getId(),
            nuevoEstado.getEstado().name(),
            timestamp,
            nuevoEstado.getDescripcion(),
            this.getHistorialEstadosDonacionSegmentada(donacionSegmentada.getId())
        );
    }

    @Override
    public EstadoDonacionSegmentadaResponse getEstadoActualDonacionSegmentada(Long idDonacionSegmentada) {
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        EstadoDonacionSegmentada estado = donacionSegmentada.getHistorialEstados().getLast();
        return new EstadoDonacionSegmentadaResponse(
                estado.getId(),
                donacionSegmentada.getId(),
                estado.getEstado().name(),
                estado.getTimestamp(),
                estado.getDescripcion()
        );
    }

    @Override
    public HistorialEstadoDonacionSegmentadaResponse getHistorialEstadosDonacionSegmentada(Long idDonacionSegmentada) {
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        return this.getHistorialEstadosResponse(donacionSegmentada.getId(), donacionSegmentada.getHistorialEstados());
    }

    @Override
    public CambioEstadoEntregaDonacionSegmentadaResponse cambioEstadoEntregaDonacionSegmentada(Long idDonacionSegmentada, CambioEstadoEntregaDonacionSegmentadaRequest request) {
        this.validateRequest(request);
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        TipoEstadoDonacion proximoEstado = this.getEstado(request.estado());
        if (!donacionSegmentada.getEstadoActual().equals(proximoEstado) && !donacionSegmentada.getEstadoActual().puedeTransicionarA(proximoEstado)) {
            throw new ConflictException("No se puede transicionar del estado " + donacionSegmentada.getEstadoActual() + " al estado " + proximoEstado);
        }
        LocalDateTime timestamp = LocalDateTime.now();
        EstadoEntregaDonacionSegmentada nuevoEstado = new EstadoEntregaDonacionSegmentada(
                null,
                donacionSegmentada.getId(),
                request.idCamion(),
                proximoEstado,
                request.descripcionEstado(),
                request.fotos(),
                request.personaQueRecibio(),
                timestamp
        );
        donacionSegmentada.setEstadoActual(proximoEstado);
        donacionSegmentada.agregarEstadoEntrega(nuevoEstado);
        donacionSegmentadaRepository.save(donacionSegmentada);

        if (proximoEstado == TipoEstadoDonacion.ENTREGADA) {
            actualizarCoberturaDeNecesidad(donacionSegmentada);
        }

        if (proximoEstado == TipoEstadoDonacion.ENTREGA_FALLIDA) {
            liberarNecesidadDeEntregaFallida(donacionSegmentada);
        }

        return new CambioEstadoEntregaDonacionSegmentadaResponse(
                nuevoEstado.getId(),
                donacionSegmentada.getId(),
                nuevoEstado.getIdDonacionSegmentada(),
                nuevoEstado.getIdCamion(),
                nuevoEstado.getEstado().name(),
                nuevoEstado.getDescripcion(),
                nuevoEstado.getFotosEvidencia(),
                nuevoEstado.getPersonaQueRecibio(),
                timestamp,
                this.getHistorialEstadosEntregaResponse(nuevoEstado.getIdDonacionSegmentada(), donacionSegmentada.getHistorialEntregas())
        );
    }

    @Override
    public EstadoEntregaDonacionSegmentadaResponse getEstadoEntregaActualDonacionSegmentada(Long idDonacionSegmentada) {
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        EstadoEntregaDonacionSegmentada estado = donacionSegmentada.getHistorialEntregas().getLast();
        return new EstadoEntregaDonacionSegmentadaResponse(
                estado.getId(),
                donacionSegmentada.getId(),
                estado.getIdCamion(),
                estado.getEstado().name(),
                estado.getDescripcion(),
                estado.getFotosEvidencia(),
                estado.getPersonaQueRecibio(),
                estado.getTimestamp()
        );
    }

    @Override
    public HistorialEstadoEntregaDonacionSegmentadaResponse getHistorialEstadosEntregaDonacionSegmentada(Long idDonacionSegmentada) {
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        return this.getHistorialEstadosEntregaResponse(donacionSegmentada.getId(), donacionSegmentada.getHistorialEntregas());
    }

    private Dimensiones toDimensiones(DimensionesDTO dto) {
        return dto == null ? null : new Dimensiones(dto.alto(), dto.ancho(), dto.profundidad());
    }

    private DimensionesDTO toDimensionesDTO(Dimensiones dimensiones) {
        return dimensiones == null ? null : new DimensionesDTO(dimensiones.getAlto(), dimensiones.getAncho(), dimensiones.getProfundidad());
    }

    @Override
    public DonacionSegmentadaResponse toResponse(DonacionSegmentada donacionSegmentada) {
        var entidad = entidadAsignada(donacionSegmentada);
        return new DonacionSegmentadaResponse(
                donacionSegmentada.getId(),
                donacionSegmentada.getDonacion().getId(),
                donacionSegmentada.getDonante().getId(),
                donacionSegmentada.getSubcategoria().getId(),
                itemDonacionService.toResponse(donacionSegmentada.getItemsADonar()).items(),
                donacionSegmentada.getCantidad(),
                donacionSegmentada.getUnidad().name(),
                donacionSegmentada.getPeso(),
                this.toDimensionesDTO(donacionSegmentada.getDimensiones()),
                donacionSegmentada.getEstadoActual().name(),
                donacionSegmentada.getFechaRegistro(),
                this.getHistorialEstadosResponse(donacionSegmentada.getId(), donacionSegmentada.getHistorialEstados()),
                (donacionSegmentada.getHistorialEntregas() != null && !donacionSegmentada.getHistorialEntregas().isEmpty()) ? this.getHistorialEstadosEntregaResponse(donacionSegmentada.getId(), donacionSegmentada.getHistorialEntregas()) : null,
                donacionSegmentada.getSubcategoria().getCategoria() == null ? null : donacionSegmentada.getSubcategoria().getCategoria().getNombre(),
                donacionSegmentada.getSubcategoria().getNombre(),
                entidad == null ? null : entidad.getId(),
                entidad == null ? null : entidad.getRazonSocial()
        );
    }

    // Entidad de la propuesta que se confirmó para esta donación (null si todavía no se asignó)
    private ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria entidadAsignada(DonacionSegmentada donacion) {
        // Es un dato informativo: si falla, el listado de donaciones se devuelve igual, sin la entidad
        try {
            PropuestaAsignacion asignada = propuestaAsignacionRepository.findByDonacionAsignada(donacion.getId());
            if (asignada == null || asignada.getNecesidad() == null || asignada.getNecesidad().getSolicitud() == null) return null;
            return asignada.getNecesidad().getSolicitud().getEntidadSolicitante();
        } catch (RuntimeException e) {
            log.warn("No se pudo obtener la entidad asignada de la donación {}: {}", donacion.getId(), e.getMessage());
            return null;
        }
    }

    private HistorialEstadoDonacionSegmentadaResponse getHistorialEstadosResponse(Long idDonacion, List<EstadoDonacionSegmentada> historialEstados) {
        return new HistorialEstadoDonacionSegmentadaResponse(
                idDonacion,
                historialEstados.stream().map(this::toResponseState).toList()
        );
    }

    private EstadoDonacionSegmentadaResponse toResponseState(EstadoDonacionSegmentada estado) {
        return new EstadoDonacionSegmentadaResponse(
                estado.getId(),
                estado.getIdDonacionSegmentada(),
                estado.getEstado().name(),
                estado.getTimestamp(),
                estado.getDescripcion()
        );
    }

    private HistorialEstadoEntregaDonacionSegmentadaResponse getHistorialEstadosEntregaResponse(Long idDonacion, List<EstadoEntregaDonacionSegmentada> historialEstados) {
        return new HistorialEstadoEntregaDonacionSegmentadaResponse(
                idDonacion,
                historialEstados.stream().map(this::toResponseEntrega).toList()
        );
    }

    private EstadoEntregaDonacionSegmentadaResponse toResponseEntrega(EstadoEntregaDonacionSegmentada estado) {
        return new EstadoEntregaDonacionSegmentadaResponse(
                estado.getId(),
                estado.getIdDonacionSegmentada(),
                estado.getIdCamion() != null ? estado.getIdCamion() : null,
                estado.getEstado().name(),
                estado.getDescripcion(),
                (estado.getFotosEvidencia() != null && !estado.getFotosEvidencia().isEmpty()) ? estado.getFotosEvidencia() : null,
                estado.getPersonaQueRecibio() != null ? estado.getPersonaQueRecibio() : null,
                estado.getTimestamp()
        );
    }

    @Override
    public void deleteByDonacion(Long idDonacion) {
        this.findByDonacion(idDonacion)
                .donacionesSegmentadas()
                .stream()
                .map(DonacionSegmentadaResponse::idDonacionSegmentada)
                .forEach(this::delete);
    }

    @Override
    public void deleteByBien(Long idBien) {
        this.findByBien(idBien, null, null)
                .donacionesSegmentadas()
                .stream()
                .map(DonacionSegmentadaResponse::idDonacionSegmentada)
                .forEach(this::delete);
    }

    @Override
    public void delete(Long idDonacionSegmentada) {
        donacionSegmentadaRepository.delete(idDonacionSegmentada);
    }

    @Override
    @Transactional
    public void procesoMatchmaking() {
        List<DonacionSegmentada> donacionesPendientes = donacionSegmentadaRepository.findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO);
        List<Necesidad> necesidadesActivas = necesidadRepository.findNecesidadesActivas();

        List<PropuestaAsignacion> vigentesAnteriores = propuestaAsignacionRepository.findByVigenteTrue();
        if (vigentesAnteriores != null && !vigentesAnteriores.isEmpty()) {
            vigentesAnteriores.forEach(PropuestaAsignacion::marcarComoNoVigente);
            propuestaAsignacionRepository.saveAll(vigentesAnteriores);
        }

        for (DonacionSegmentada donacion : donacionesPendientes) {
            List<List<PropuestaCruce>> rankingsPorAlgoritmo = new ArrayList<>();
            for (AlgoritmoMatchmaking algoritmo : this.algoritmosMatchmaking) {
                rankingsPorAlgoritmo.add(algoritmo.generarRanking(necesidadesActivas, donacion));
            }
            buscarCoincidenciasYPersistir(donacion, rankingsPorAlgoritmo);
        }
    }

    @Override
    @Transactional
    public void asignarDonacionDePropuesta(Long idPropuesta) {
        PropuestaAsignacion asignacion = propuestaAsignacionRepository.findById(idPropuesta);
        if (asignacion == null) {
            throw new ResourceNotFoundException("No se encontró la propuesta de asignación con id: " + idPropuesta);
        }
        DonacionSegmentada donacion = asignacion.getDonacion();
        Necesidad necesidad = asignacion.getNecesidad();

        if (donacion.getEstadoActual() != TipoEstadoDonacion.EN_DEPOSITO) {
            throw new ConflictException("La donación segmentada ya no se encuentra pendiente de asignación");
        }

        // Antes de tocar nada: si la entidad o el donante no tienen a quién avisar, se rechaza con un 400 claro
        notificacionAsignacionService.validarContactos(donacion, necesidad.getSolicitud().getEntidadSolicitante());

        List<PropuestaAsignacion> propuestasDeLaDonacion = propuestaAsignacionRepository.findByDonacion(donacion.getId());
        if (propuestasDeLaDonacion != null && !propuestasDeLaDonacion.isEmpty()) {
            propuestasDeLaDonacion.forEach(PropuestaAsignacion::marcarComoNoVigente);
            propuestaAsignacionRepository.saveAll(propuestasDeLaDonacion);
        }

        asignacion.marcarComoAsignada();
        asignacion.marcarComoNoVigente();
        donacion.marcarComoAsignada();
        // Cubierta solo si la donación alcanza lo que falta; si es parcial sigue activa para otras donaciones
        necesidad.registrarAsignacion(donacion.getCantidad());

        propuestaAsignacionRepository.save(asignacion);
        donacionSegmentadaRepository.save(donacion);
        necesidadRepository.save(necesidad);

        // Aviso a logística (RabbitMQ) para que cree la entrega. DonacionAsignadaPublisher lo publica
        // recién cuando la transacción hace commit, así no se crea una entrega de una asignación revertida
        eventPublisher.publishEvent(DonacionAsignadaEvent.de(donacion, necesidad.getSolicitud().getEntidadSolicitante()));

        notificacionAsignacionService.notificarEntidad(donacion, necesidad.getSolicitud().getEntidadSolicitante());

        notificacionAsignacionService.notificarDonante(donacion, necesidad.getSolicitud().getEntidadSolicitante());
    }

    private void buscarCoincidenciasYPersistir(
        DonacionSegmentada donacion,
        List<List<PropuestaCruce>> rankingsPorAlgoritmo
    ) {
        Set<Long> idsComunesATodos = calcularInterseccionIds(rankingsPorAlgoritmo);

        for (List<PropuestaCruce> propuestasDeAlgoritmo : rankingsPorAlgoritmo) {
            analizarYGuardarPropuestas(propuestasDeAlgoritmo, idsComunesATodos, donacion);
        }
    }

    private Set<Long> calcularInterseccionIds(List<List<PropuestaCruce>> rankingsPorAlgoritmo) {
        if (rankingsPorAlgoritmo.isEmpty()) {
            return Collections.emptySet();
        }

        // Inicializamos la intersección con los IDs del primer algoritmo
        Set<Long> interseccion = new HashSet<>(extraerIdsNecesidades(rankingsPorAlgoritmo.get(0)));

        // Retenemos únicamente los IDs que también existan en los rankings restantes
        for (int i = 1; i < rankingsPorAlgoritmo.size(); i++) {
            interseccion.retainAll(extraerIdsNecesidades(rankingsPorAlgoritmo.get(i)));
        }

        return interseccion;
    }

    private Set<Long> extraerIdsNecesidades(List<PropuestaCruce> propuestas) {
        return propuestas.stream()
            .map(propuesta -> propuesta.necesidad().getId())
            .collect(Collectors.toSet());
    }

    private void analizarYGuardarPropuestas(
        List<PropuestaCruce> propuestas,
        Set<Long> idsComunesATodos,
        DonacionSegmentada donacion
    ) {
        LocalDate hoy = LocalDate.now();
        List<PropuestaAsignacion> propuestasAPersistir = propuestas.stream()
            .map(propuesta -> new PropuestaAsignacion(
                null,
                donacion,
                propuesta.necesidad(),
                propuesta.score(),
                propuesta.nombreAlgoritmo(),
                idsComunesATodos.contains(propuesta.necesidad().getId()),
                false, // asignada
                true,  // vigente
                hoy
            ))
            .toList();

        if (!propuestasAPersistir.isEmpty()) {
            propuestaAsignacionRepository.saveAll(propuestasAPersistir);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PropuestasDashboardResponse obtenerPropuestasParaDashboard() {
        List<DonacionSegmentada> donacionesPendientes = donacionSegmentadaRepository
            .findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO)
            .stream()
            .sorted(Comparator.comparing(DonacionSegmentada::getFechaRegistro, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(DonacionSegmentada::getId, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

        List<PropuestaAsignacion> vigentes = propuestaAsignacionRepository.findByVigenteTrue();
        return new PropuestasDashboardResponse(armarDonacionesPendientes(donacionesPendientes, vigentes));
    }

    // Tope de donaciones por página, para que nadie pida "todas" por este camino
    private static final int TAMANIO_MAXIMO_PAGINA = 50;

    @Override
    @Transactional(readOnly = true)
    public PropuestasDashboardResponse obtenerPropuestasParaDashboard(int pagina, int tamanio) {
        int tamanioSeguro = Math.max(1, Math.min(tamanio, TAMANIO_MAXIMO_PAGINA));
        long total = donacionSegmentadaRepository.countByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO);
        int totalPaginas = (int) Math.ceil(total / (double) tamanioSeguro);

        // Una página inexistente devuelve la última, en vez de una lista vacía
        int paginaSegura = Math.max(0, pagina);
        if (totalPaginas > 0 && paginaSegura >= totalPaginas) {
            paginaSegura = totalPaginas - 1;
        }

        List<DonacionSegmentada> pendientes = donacionSegmentadaRepository
            .findByTipoEstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO, paginaSegura, tamanioSeguro);

        // Solo las propuestas de las donaciones de esta página, no todas las vigentes
        List<Long> idsDePagina = pendientes.stream().map(DonacionSegmentada::getId).toList();
        List<PropuestaAsignacion> vigentes = propuestaAsignacionRepository.findVigentesByDonaciones(idsDePagina);

        return new PropuestasDashboardResponse(
            armarDonacionesPendientes(pendientes, vigentes), total, paginaSegura, tamanioSeguro, totalPaginas);
    }

    private List<DonacionPendienteAsignacionResponse> armarDonacionesPendientes(
        List<DonacionSegmentada> donacionesPendientes,
        List<PropuestaAsignacion> vigentes
    ) {
        Map<Long, List<PropuestaAsignacion>> propuestasPorDonacion = vigentes.stream()
            .filter(p -> p != null && p.getDonacion() != null && p.getDonacion().getId() != null)
            .collect(Collectors.groupingBy(p -> p.getDonacion().getId()));

        return donacionesPendientes.stream()
            .map(donacion -> construirDonacionPendienteResponse(
                donacion,
                propuestasPorDonacion.getOrDefault(donacion.getId(), List.of())
            ))
            .toList();
    }

    private DonacionPendienteAsignacionResponse construirDonacionPendienteResponse(
        DonacionSegmentada donacion,
        List<PropuestaAsignacion> propuestasDeDonacion
    ) {
        List<PropuestaAsignacion> ordenadas = propuestasDeDonacion.stream()
            .sorted(Comparator.comparingDouble(PropuestaAsignacion::getScore).reversed())
            .toList();

        Map<Long, PropuestaAsignacionResponse> coincidenciasUnicas = new LinkedHashMap<>();
        for (PropuestaAsignacion propuesta : ordenadas) {
            if (!propuesta.isCoincideConTodos() || propuesta.getNecesidad() == null) {
                continue;
            }
            coincidenciasUnicas.putIfAbsent(
                propuesta.getNecesidad().getId(),
                PropuestaAsignacionResponse.fromEntity(propuesta)
            );
        }
        List<PropuestaAsignacionResponse> coincidencias = new ArrayList<>(coincidenciasUnicas.values());

        Map<String, List<PropuestaAsignacionResponse>> porAlgoritmo = ordenadas.stream()
            .collect(Collectors.groupingBy(
                PropuestaAsignacion::getNombreAlgoritmo,
                LinkedHashMap::new,
                Collectors.mapping(PropuestaAsignacionResponse::fromEntity, Collectors.toList())
            ));

        return DonacionPendienteAsignacionResponse.fromEntity(donacion, coincidencias, porAlgoritmo);
    }

    private void actualizarCoberturaDeNecesidad(DonacionSegmentada donacionSegmentada) {
        try {
            PropuestaAsignacion propuesta = propuestaAsignacionRepository.findByDonacionAsignada(donacionSegmentada.getId());
            if (propuesta == null || propuesta.getNecesidad() == null) return;

            Necesidad necesidad = propuesta.getNecesidad();
            necesidad.actualizarCobertura(donacionSegmentada.getCantidad());

            EstadoNecesidad nuevoEstado = new EstadoNecesidad(
                null,
                necesidad.getId(),
                LocalDateTime.now(),
                necesidad.getTipoEstadoNecesidad(),
                "Cobertura actualizada por entrega de donación #" + donacionSegmentada.getId()
            );
            necesidad.agregarEstado(nuevoEstado);
            necesidadRepository.save(necesidad);
        } catch (Exception e) {
            System.err.println("No se pudo actualizar cobertura de necesidad para donación "
                + donacionSegmentada.getId() + ": " + e.getMessage());
        }
    }

    // Si la entrega falla, la necesidad deja de figurar como cubierta: vuelve a lo que realmente se entregó
    private void liberarNecesidadDeEntregaFallida(DonacionSegmentada donacionSegmentada) {
        try {
            PropuestaAsignacion propuesta = propuestaAsignacionRepository.findByDonacionAsignada(donacionSegmentada.getId());
            if (propuesta == null || propuesta.getNecesidad() == null) return;
            Necesidad necesidad = propuesta.getNecesidad();
            necesidad.recalcularEstadoPorCobertura();
            necesidad.agregarEstado(new EstadoNecesidad(
                null,
                necesidad.getId(),
                LocalDateTime.now(),
                necesidad.getTipoEstadoNecesidad(),
                "La entrega de la donación #" + donacionSegmentada.getId() + " falló: la cobertura vuelve a lo realmente entregado"
            ));
            necesidadRepository.save(necesidad);
        } catch (Exception e) {
            System.err.println("No se pudo liberar la necesidad de la donación "
                + donacionSegmentada.getId() + ": " + e.getMessage());
        }
    }
}
