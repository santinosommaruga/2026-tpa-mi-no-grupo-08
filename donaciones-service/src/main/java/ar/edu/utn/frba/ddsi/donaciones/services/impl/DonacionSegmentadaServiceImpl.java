package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.ColeccionDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DimensionesDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Dimensiones;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.HistorialEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.CambioEstadoDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.CambioEstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.HistorialEstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Stack;

@Service
public class DonacionSegmentadaServiceImpl implements DonacionSegmentadaService {

    private final DonanteService donanteService;
    private final SubcategoriaService subcategoriaService;
    private final DonacionService donacionService;
    private final BienService bienService;

    private final DonacionSegmentadaRepository donacionSegmentadaRepository;

    // TODO mejorar
    private String mensaje_donacion = "La donacion segmentada se encuentra en deposito";

    public DonacionSegmentadaServiceImpl(@Lazy DonanteService donanteService,
                                         SubcategoriaService subcategoriaService,
                                         DonacionService donacionService,
                                         BienService bienService,
                                         DonacionSegmentadaRepository donacionSegmentadaRepository) {
        this.donanteService = donanteService;
        this.subcategoriaService = subcategoriaService;
        this.donacionService = donacionService;
        this.bienService = bienService;
        this.donacionSegmentadaRepository = donacionSegmentadaRepository;
    }

    private TipoEstadoDonacion getEstado(String estado) {
        return EnumHandler.getEnumValueOrThrow(TipoEstadoDonacion.class, estado);
    }
    private void validateRequest(DonacionSegmentadaRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.idBien() == null) throw new BusinessException("El bien de la donacion segmentada no debe ser nulo");
        if(request.idSubcategoria() == null) throw new BusinessException("La subcategoria de la donacion segmentada no debe ser nula");
        if(request.idDonacion() == null) throw new BusinessException("La donacion de la donacion segmentada no debe ser nula");
        if(request.idDonante() == null) throw new BusinessException("El donante de la donacion segmentada no debe ser nulo");
        if(request.unidad() == null) throw new BusinessException("La unidad de la donacion segmentada no debe ser nula");
        if(request.cantidad() == null || request.cantidad() <= 0) throw new BusinessException("La cantidad de la donacion segmentada debe ser mayor a cero");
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
    private Unidad getUnidad(String unidad) {
        return EnumHandler.getEnumValueOrThrow(Unidad.class, unidad);
    }

    private List<EstadoDonacionSegmentada> getHistorialEstadosSolicitud(List<EstadoDonacionSegmentadaResponse> historialResponse) {
        Stack<EstadoDonacionSegmentada> historialEstados = new Stack<>();
        historialResponse.forEach(
                response ->
            historialEstados.add(new EstadoDonacionSegmentada(
                    response.idEstadoDonacion(),
                    response.idDonacionSegmentada(),
                    this.getEstado(response.estado()),
                    response.timestamp(),
                    response.descripcion()
            ))
        );
        return historialEstados;
    }
    private List<EstadoEntregaDonacionSegmentada> getHistorialEstadosEntregaDonacionSegmentada(List<EstadoEntregaDonacionSegmentadaResponse> historialResponse) {
        Stack<EstadoEntregaDonacionSegmentada> historialEstados = new Stack<>();
        historialResponse.forEach(
                response ->
            historialEstados.add(new EstadoEntregaDonacionSegmentada(
                    response.idEstadoEntregaDonacion(),
                    response.idDonacionSegmentada(),
                    response.idCamion(),
                    this.getEstado(response.estado()),
                    response.descripcion(),
                    response.fotos(),
                    response.personaQueRecibio(),
                    response.timestamp()
            ))
        );
        return historialEstados;
    }
    @Override
    public DonacionSegmentada getDonacionSegmentada(DonacionSegmentadaRequest donacionSegmentadaRequest) {
        DonacionSegmentadaResponse donacionSegmentadaResponse = this.findOrCreate(donacionSegmentadaRequest);
        return donacionSegmentadaRepository.findByID(donacionSegmentadaResponse.idDonacionSegmentada());
    }
    @Override
    public DonacionSegmentadaResponse create(DonacionSegmentadaRequest request) {
        validateRequest(request);
        Donacion donacion = donacionService.getDonacion(request.idDonacion());
        Donante donante = donanteService.getDonante(request.idDonante());
        Subcategoria subcategoria = subcategoriaService.getSubcategoria(request.idSubcategoria());
        Bien bien = bienService.getBien(request.idBien());
        Unidad unidad = this.getUnidad(request.unidad());
        LocalDate fechaRegistro = LocalDate.now();

        TipoEstadoDonacion estadoInicial = TipoEstadoDonacion.EN_DEPOSITO;

        DonacionSegmentada donacionSegmentada = new DonacionSegmentada(
                null,
                bien,
                subcategoria,
                donacion,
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
        public DonacionSegmentadaResponse findOrCreate(DonacionSegmentadaRequest donacionSegmentadaRequest) {
            if (donacionSegmentadaRequest == null) return null;
            if (donacionSegmentadaRequest.idDonacionSegmentada() == null) {
                return create(donacionSegmentadaRequest);
            }
            DonacionSegmentada donacion = donacionSegmentadaRepository.findByID(donacionSegmentadaRequest.idDonacionSegmentada());
            return donacion != null ? toResponse(donacion) : create(donacionSegmentadaRequest);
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

    @Override public CambioEstadoDonacionSegmentadaResponse cambioEstadoDonacionSegmentada(Long idDonacionSegmentada, CambioEstadoDonacionSegmentadaRequest request) {
        this.validateRequest(request);
        DonacionSegmentada donacionSegmentada = this.getDonacionSegmentada(idDonacionSegmentada);
        TipoEstadoDonacion proximoEstado = this.getEstado(request.estado());
        if (!donacionSegmentada.getEstadoActual().equals(proximoEstado) && !donacionSegmentada.getEstadoActual().puedeTransicionarA(proximoEstado)) {
            throw new ConflictException("No se puede transicionar del estado " + donacionSegmentada.getEstadoActual() + " al estado " + proximoEstado);
        }
        LocalDateTime timestamp = LocalDateTime.now();
        EstadoDonacionSegmentada nuevoEstado = new EstadoDonacionSegmentada( null, donacionSegmentada.getId(), proximoEstado, timestamp, request.descripcionEstado() );
        donacionSegmentada.setEstadoActual(proximoEstado);
        donacionSegmentada.agregarEstado(nuevoEstado);
        donacionSegmentadaRepository.save(donacionSegmentada);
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
        return new DonacionSegmentadaResponse(
                donacionSegmentada.getId(),
                donacionSegmentada.getDonacion().getId(),
                donacionSegmentada.getDonante().getId(),
                donacionSegmentada.getSubcategoria().getId(),
                donacionSegmentada.getBien().getId(),
                donacionSegmentada.getCantidad(),
                donacionSegmentada.getUnidad().name(),
                donacionSegmentada.getPeso(),
                this.toDimensionesDTO(donacionSegmentada.getDimensiones()),
                donacionSegmentada.getEstadoActual().name(),
                donacionSegmentada.getFechaRegistro(),
                this.getHistorialEstadosResponse(donacionSegmentada.getId(), donacionSegmentada.getHistorialEstados()),
                (donacionSegmentada.getHistorialEntregas() != null && !donacionSegmentada.getHistorialEntregas().isEmpty()) ? this.getHistorialEstadosEntregaResponse(donacionSegmentada.getId(), donacionSegmentada.getHistorialEntregas()) : null
        );
    }

    private HistorialEstadoDonacionSegmentadaResponse getHistorialEstadosResponse(Long idDonacion, List<EstadoDonacionSegmentada> historialEstados) {
        return new HistorialEstadoDonacionSegmentadaResponse(
                idDonacion,
                historialEstados.stream().map(this::toResponse).toList()
        );
    }
    private EstadoDonacionSegmentadaResponse toResponse(EstadoDonacionSegmentada estadoDonacionSegmentada) {
        return new EstadoDonacionSegmentadaResponse(
                estadoDonacionSegmentada.getId(),
                estadoDonacionSegmentada.getIdDonacionSegmentada(),
                estadoDonacionSegmentada.getEstado().name(),
                estadoDonacionSegmentada.getTimestamp(),
                estadoDonacionSegmentada.getDescripcion()
        );
    }
    private HistorialEstadoEntregaDonacionSegmentadaResponse getHistorialEstadosEntregaResponse(Long idDonacion, List<EstadoEntregaDonacionSegmentada> historialEstados) {
        return new HistorialEstadoEntregaDonacionSegmentadaResponse(
                idDonacion,
                historialEstados.stream().map(this::toResponse).toList()
        );
    }
    private EstadoEntregaDonacionSegmentadaResponse toResponse(EstadoEntregaDonacionSegmentada estadoEntregaDonacionSegmentada) {
        return new EstadoEntregaDonacionSegmentadaResponse(
                estadoEntregaDonacionSegmentada.getId(),
                estadoEntregaDonacionSegmentada.getIdDonacionSegmentada(),
                estadoEntregaDonacionSegmentada.getIdCamion() != null ? estadoEntregaDonacionSegmentada.getIdCamion() : null,
                estadoEntregaDonacionSegmentada.getEstado().name(),
                estadoEntregaDonacionSegmentada.getDescripcion(),
                (estadoEntregaDonacionSegmentada.getFotosEvidencia() != null && !estadoEntregaDonacionSegmentada.getFotosEvidencia().isEmpty()) ? estadoEntregaDonacionSegmentada.getFotosEvidencia() : null,
                estadoEntregaDonacionSegmentada.getPersonaQueRecibio() != null ? estadoEntregaDonacionSegmentada.getPersonaQueRecibio() : null,
                estadoEntregaDonacionSegmentada.getTimestamp()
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
}
