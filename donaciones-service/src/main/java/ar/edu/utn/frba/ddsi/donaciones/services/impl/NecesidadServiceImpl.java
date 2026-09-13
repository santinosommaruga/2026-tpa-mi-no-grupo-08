package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.ColeccionNecesidadesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.CambioEstadoNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.CambioEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.EstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.NecesidadesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoEstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NecesidadService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SolicitudService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SubcategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Stack;

@Service
public class NecesidadServiceImpl implements NecesidadService {

    private final SubcategoriaService subcategoriaService;
    private final SolicitudService solicitudService;

    private final NecesidadRepository necesidadRepository;

    public NecesidadServiceImpl(
            SubcategoriaService subcategoriaService,
            @Lazy SolicitudService solicitudService,
            NecesidadRepository necesidadRepository
    ) {
        this.subcategoriaService = subcategoriaService;
        this.solicitudService = solicitudService;
        this.necesidadRepository = necesidadRepository;
    }

    // TODO Implementar esto bien
    private String mensaje_solicitud = "La Necesidad aun no se encuentra asignada";

    private void validateRequest(NecesidadRequest request) {

        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.solicitudRequest() == null) throw new BusinessException("El idSolicitud de la Solicitud no debe ser nulo");
        if(request.subcategoriaRequest() == null) throw  new BusinessException("El idSolicitud de la Subcategoria no debe ser nulo");
        if(request.descripcion() == null || request.descripcion().isEmpty()) throw new BusinessException("La necesidad debe tener una descripcion");
        if(request.cantidad() <= 0) throw new BusinessException("La necesidad debe tener una cantidad superior a 0");
        if(request.unidad() == null) throw new BusinessException("La Unidad de la necesidad no debe ser nula");
    }
    private void validateRequest(CambioEstadoNecesidadRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.estado() == null || request.estado().isEmpty()) throw new BusinessException("El estado no puede estar vacio");
        if(request.descripcionEstado() == null || request.descripcionEstado().isEmpty()) throw new BusinessException("La descripcion del estado no puede estar vacio");
    }
    private Unidad getUnidad(String unidad) {
        return EnumHandler.getEnumValueOrThrow(Unidad.class, unidad);
    }
    @Override
    public Necesidad getNecesidad(Long idNecesidad) {
        Necesidad necesidad = necesidadRepository.findByID(idNecesidad);
        if(necesidad == null) throw new ResourceNotFoundException("La Necesidad" + idNecesidad + " no se encuentra en el repositorio");
        return necesidad;
    }
    @Override
    public Necesidad getNecesidad(NecesidadRequest necesidadRequest) {
        NecesidadResponse necesidadResponse = this.findOrCreate(necesidadRequest);
        Subcategoria subcategoria = subcategoriaService.getSubcategoria(necesidadResponse.subcategoriaResponse().idSubcategoria());
        Solicitud solicitud = solicitudService.getSolicitud(necesidadResponse.solicitudResponse().idSolicitud());
        Unidad unidad = this.getUnidad(necesidadResponse.unidad());
        TipoEstadoNecesidad tipoEstadoNecesidad = this.getEstado(necesidadResponse.estado());
        Stack<ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad> historialEstados = this.getHistorialEstadosNecesidad(necesidadResponse.historialEstados().historialEstados());
        Necesidad necesidad = new Necesidad(
                necesidadResponse.idNecesidad(),
                necesidadResponse.fechaRegistro(),
                subcategoria,
                necesidadResponse.descripcion(),
                solicitud,
                necesidadResponse.cantidad(),
                unidad,
                tipoEstadoNecesidad,
                historialEstados
        );
        return necesidad;
    }
    private Stack<ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad> getHistorialEstadosNecesidad(List<EstadoNecesidadResponse> historialResponse) {
        Stack<ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad> historialEstados = new Stack<>();
        historialResponse.reversed().forEach(
                response ->
            historialEstados.push(new ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad(
                    response.idEstado(),
                    response.idNecesidad(),
                    response.timestamp(),
                    this.getEstado(response.estado()),
                    response.descripcion()
            ))
        );
        return historialEstados;
    }
    private TipoEstadoNecesidad getEstado(String estado) {
        return EnumHandler.getEnumValueOrThrow(TipoEstadoNecesidad.class, estado);
    }
    @Override
    public NecesidadResponse toResponse(Necesidad necesidad) {
        return new NecesidadResponse(
                necesidad.getId(),
                subcategoriaService.toResponse(necesidad.getSubcategoria()),
                solicitudService.toResponse(necesidad.getSolicitud()),
                necesidad.getFechaRegistro(),
                necesidad.getDescripcion(),
                necesidad.getCantidad(),
                necesidad.getUnidad().name(),
                necesidad.getTipoEstadoNecesidad().name(),
                this.toResponse(necesidad.getId(), necesidad.getHistorialEstados())
        );
    }
    public HistorialEstadoNecesidadResponse toResponse(Long idNecesidad, List<ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad> historialEstados) {
        return new HistorialEstadoNecesidadResponse(
                idNecesidad,
                historialEstados.stream().map(this::toResponse).toList()
        );
    }
    public EstadoNecesidadResponse toResponse(ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad estadoNecesidad) {
        return new EstadoNecesidadResponse(
                estadoNecesidad.getId(),
                estadoNecesidad.getIdNecesidad(),
                estadoNecesidad.getTimestamp(),
                estadoNecesidad.getTipoEstadoNecesidad().name(),
                estadoNecesidad.getDescripcion()
        );
    }
    @Override
    public NecesidadResponse create(NecesidadRequest request) {
        validateRequest(request);

        Subcategoria subcategoria = subcategoriaService.getSubcategoria(request.subcategoriaRequest());
        Solicitud solicitud = solicitudService.getSolicitud(request.solicitudRequest());
        Unidad unidad = this.getUnidad(request.unidad());
        LocalDate fechaRegistro = LocalDate.now();
        TipoEstadoNecesidad estadoInicial = TipoEstadoNecesidad.NO_CUBIERTA;

        Necesidad necesidad = new Necesidad(
                null,
                fechaRegistro,
                subcategoria,
                request.descripcion(),
                solicitud,
                request.cantidad(),
                unidad,
                estadoInicial,
                new Stack<>()
        );

        necesidad = necesidadRepository.save(necesidad);

        LocalDateTime timestamp = LocalDateTime.now();

        ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad estadoNecesidad = new ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad(
                null,
                necesidad.getId(),
                timestamp,
                estadoInicial,
                mensaje_solicitud
        );
        estadoNecesidad = necesidadRepository.actualizarEstado(estadoNecesidad);
        necesidad.agregarEstado(estadoNecesidad);
        return toResponse(necesidad);
    }

    @Override
    public NecesidadResponse update(Long idNecesidad, NecesidadRequest request) {
        validateRequest(request);

        Subcategoria subcategoria = subcategoriaService.getSubcategoria(request.subcategoriaRequest());
        Unidad unidad = this.getUnidad(request.unidad());

        Necesidad necesidad = this.getNecesidad(idNecesidad);

        necesidad.setSubcategoria(subcategoria);
        necesidad.setUnidad(unidad);
        necesidad.setDescripcion(request.descripcion());
        necesidad.setCantidad(request.cantidad());

        necesidadRepository.save(necesidad);

        return toResponse(necesidad);
    }

    @Override
    public ColeccionNecesidadesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        List<NecesidadResponse> necesidades = necesidadRepository.findAll(fechaInicio, fechaFin)
                                                .stream()
                                                .map(this::toResponse)
                                                .toList();
        return new ColeccionNecesidadesResponse(fechaInicio, fechaFin, necesidades);
    }

    @Override
    public NecesidadResponse findByID(Long idNecesidad) {
        Necesidad necesidad = this.getNecesidad(idNecesidad);
        return toResponse(necesidad);
    }
    @Override
    public NecesidadResponse findOrCreate(NecesidadRequest necesidadRequest) {
            NecesidadResponse necesidad = this.findByID(necesidadRequest.idNecesidad());
            return necesidad == null? create(necesidadRequest) : necesidad;
    }
    @Override
    public NecesidadesSegunSolicitudResponse findBySolicitud(Long idSolicitud) {
        List<NecesidadResponse> necesidades = necesidadRepository.findBySolicitud(idSolicitud)
                .stream()
                .map(this::toResponse)
                .toList();
        return new NecesidadesSegunSolicitudResponse(
                idSolicitud,
                necesidades
        );
    }

    @Override
    public NecesidadesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        TipoEstadoNecesidad tipoEstadoNecesidad = this.getEstado(estado);
        List<NecesidadResponse> necesidades = necesidadRepository.findByEstado(tipoEstadoNecesidad.name(), fechaInicio, fechaFin)
                                                .stream()
                                                .map(this::toResponse)
                                                .toList();
        return new NecesidadesSegunEstadoResponse(
                estado,
                fechaInicio,
                fechaFin,
                necesidades
        );
    }

    @Override
    public NecesidadesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        Subcategoria subcategoria = subcategoriaService.getSubcategoria(idSubcategoria);
        List<NecesidadResponse> necesidades = necesidadRepository.findBySubcategoria(subcategoria.getId(), fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new NecesidadesSegunSubcategoriaResponse(
                idSubcategoria,
                subcategoria.getNombre(),
                fechaInicio,
                fechaFin,
                necesidades
        );
    }

    @Override
    public void delete(Long idNecesidad) {
        necesidadRepository.delete(idNecesidad);
    }
    @Override
    public void deleteBySolicitud(Long idSolicitud) {
        this.findBySolicitud(idSolicitud)
                .necesidades()
                .stream()
                .map(NecesidadResponse::idNecesidad)
                .forEach(this::delete);
    }
    @Override
    public void deleteBySubcategoria(Long idSubcategoria) {
        this.findBySubcategoria(idSubcategoria, null, null)
                .necesidades()
                .stream()
                .map(NecesidadResponse::idNecesidad)
                .forEach(this::delete);
    }

    @Override
    public CambioEstadoNecesidadResponse cambioEstadoNecesidad(Long idNecesidad, CambioEstadoNecesidadRequest request) {
        this.validateRequest(request);

        Necesidad necesidad = this.getNecesidad(idNecesidad);
        TipoEstadoNecesidad proximoEstado = this.getEstado(request.estado());
        if (!necesidad.getTipoEstadoNecesidad().puedeTransicionarA(proximoEstado)) {
            throw new ConflictException("No se puede transicionar del estado " + necesidad.getTipoEstadoNecesidad() + " al estado " + proximoEstado);
        }
        LocalDateTime timestamp = LocalDateTime.now();
        ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad nuevoEstado = new ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad(
                null,
                necesidad.getId(),
                timestamp,
                proximoEstado,
                request.descripcionEstado()
        );
        necesidadRepository.actualizarEstado(nuevoEstado);

        return new CambioEstadoNecesidadResponse(
                necesidad.getId(),
                proximoEstado.name(),
                request.descripcionEstado(),
                timestamp,
                this.getHistorialEstadosNecesidad(necesidad.getId())
        );
    }

    @Override
    public EstadoNecesidadResponse getEstadoActualNecesidad(Long idNecesidad) {
        Necesidad necesidad = this.getNecesidad(idNecesidad);
        EstadoNecesidad estado = necesidad.getHistorialEstados().getLast();
        return new EstadoNecesidadResponse(
                necesidad.getId(),
                estado.getId(),
                estado.getTimestamp(),
                estado.getTipoEstadoNecesidad().name(),
                estado.getDescripcion()
        );
    }

    @Override
    public HistorialEstadoNecesidadResponse getHistorialEstadosNecesidad(Long idNecesidad) {
        Necesidad necesidad = this.getNecesidad(idNecesidad);
        return toResponse(necesidad.getId(), necesidad.getHistorialEstados());
    }
}
