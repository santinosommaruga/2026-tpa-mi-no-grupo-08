package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.ColeccionSolicitudesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.EstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.SolicitudesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial.HistorialEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.SolicitudesSegunPlazoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.SolicitudesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.EstadoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoPlazoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NecesidadService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SolicitudService;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Stack;

@Service
@AllArgsConstructor
public class SolicitudServiceImpl implements SolicitudService {

    private final NecesidadService necesidadService;
    private final EntidadBeneficiariaService entidadBeneficiariaService;

    private final SolicitudRepository solicitudRepository;
    // TODO Implementar esto bien
    private String mensaje_solicitud = "La solicitud se encuentra Pendiente de asignación";

    private void validateRequest(SolicitudRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.tipoSolicitud() == null || request.tipoSolicitud().isEmpty()) throw new BusinessException("El tipo de Solicitud no debe ser nulo");
        if(request.idEntidadBeneficiaria() == null) throw new BusinessException("El idSolicitud de la Entidad Beneficiaria no debe ser nulo");
        if(request.plazo() == null || request.plazo().isEmpty()) throw new BusinessException("El plazo de la Solicitud no debe ser nulo");
    }
    private void validateRequest(CambioPlazoSolicitudRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.plazo() == null || request.plazo().isEmpty()) throw new BusinessException("El plazo no debe ser nulo");
    }
    private void validateRequest(CambioTipoSolicitudRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.tipo() == null || request.tipo().isEmpty()) throw new BusinessException("El tipo no debe ser nulo");
    }
    private void validateRequest(CambioEstadoSolicitudRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.estado() == null || request.estado().isEmpty()) throw new BusinessException("El estado no puede estar vacio");
        if(request.descripcionEstado() == null || request.descripcionEstado().isEmpty()) throw new BusinessException("La descripcion del estado no puede estar vacio");
    }
    private EstadoSolicitud getEstadoSolicitud(String estado) {
        return EnumHandler.getEnumValueOrThrow(EstadoSolicitud.class, estado);
    }
    private TipoPlazoSolicitud getPlazo(String plazo) {
        return EnumHandler.getEnumValueOrThrow(TipoPlazoSolicitud.class, plazo);
    }
    private TipoSolicitud getTipoSolicitud(String tipoSolicitud) {
        return EnumHandler.getEnumValueOrThrow(TipoSolicitud.class, tipoSolicitud);
    }
    private Stack<ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud> getHistorialEstadosSolicitud(List<EstadoSolicitudResponse> historialResponse) {
        Stack<ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud> historialEstados = new Stack<>();
        historialResponse.reversed().forEach(
                response ->
            historialEstados.push(new ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud(
                    response.idEstado(),
                    response.idSolicitud(),
                    response.timestamp(),
                    this.getEstado(response.estado()),
                    response.descripcion()
            ))
        );
        return historialEstados;
    }
    @Override
    public Solicitud getSolicitud(Long idSolicitud) {
        Solicitud solicitud = solicitudRepository.findByID(idSolicitud);
        if(solicitud == null) throw new ResourceNotFoundException("La solicitud con idSolicitud " + idSolicitud + " no se encuentra en el repositorio");
        return solicitud;
    }
    @Override
    public Solicitud getSolicitud(SolicitudRequest solicitudRequest) {
        SolicitudResponse solicitudResponse = this.findOrCreate(solicitudRequest);
        TipoSolicitud tipoSolicitud = this.getTipoSolicitud(solicitudResponse.tipoSolicitud());
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadBeneficiaria(solicitudResponse.idEntidadBeneficiaria());
        EstadoSolicitud estadoSolicitud = this.getEstadoSolicitud(solicitudResponse.estado());
        TipoPlazoSolicitud plazoSolicitud = this.getPlazo(solicitudResponse.plazo());
        Stack<ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud> historialEstados = this.getHistorialEstadosSolicitud(solicitudResponse.historialEstados().historialEstados());
        Solicitud solicitud = new Solicitud(
                solicitudResponse.idSolicitud(),
                solicitudResponse.fechaRegistro(),
                tipoSolicitud,
                entidadBeneficiaria,
                estadoSolicitud,
                plazoSolicitud,
                historialEstados
        );
        return solicitud;
    }
    private EstadoSolicitud getEstado(String estado) {
        return EnumHandler.getEnumValueOrThrow(EstadoSolicitud.class, estado);
    }
    @Override
    public SolicitudResponse toResponse(Solicitud solicitud) {
        return new SolicitudResponse(
                solicitud.getId(),
                solicitud.getFechaRegistro(),
                solicitud.getTipoSolicitud().name(),
                solicitud.getEntidadSolicitante().getId(),
                solicitud.getEstadoSolicitud().name(),
                solicitud.getTipoPlazoSolicitud().name(),
                this.toResponse(solicitud.getId(), solicitud.getHistorialEstados())
        );
    }
    private HistorialEstadoSolicitudResponse toResponse(Long idSolicitud, List<ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud> historialEstados) {
        return new HistorialEstadoSolicitudResponse(
                idSolicitud,
                historialEstados.stream().map(this::toResponse).toList()
        );
    }
    private EstadoSolicitudResponse toResponse(ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud estadoSolicitud) {
        return new EstadoSolicitudResponse(
                estadoSolicitud.getId(),
                estadoSolicitud.getIdSolicitud(),
                estadoSolicitud.getTimestamp(),
                estadoSolicitud.getEstadoSolicitud().name(),
                estadoSolicitud.getDescripcion()
        );
    }
    @Override
    public SolicitudResponse create(SolicitudRequest request) {
        validateRequest(request);

        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadBeneficiaria(request.idEntidadBeneficiaria());
        TipoPlazoSolicitud tipoPlazoSolicitud = this.getPlazo(request.plazo());
        TipoSolicitud tipoSolicitud = this.getTipoSolicitud(request.tipoSolicitud());
        LocalDate fechaRegistro = LocalDate.now();

        EstadoSolicitud estadoInicial = EstadoSolicitud.PENDIENTE;

        Solicitud solicitud = new Solicitud(null,
                fechaRegistro,
                tipoSolicitud,
                entidadBeneficiaria,
                estadoInicial,
                tipoPlazoSolicitud,
                new Stack<>());

        solicitud = solicitudRepository.save(solicitud);

        LocalDateTime timestamp = LocalDateTime.now();

        ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud estadoSolicitud = new ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud(
                null,
                solicitud.getId(),
                timestamp,
                estadoInicial,
                mensaje_solicitud
        );
        estadoSolicitud = solicitudRepository.actualizarEstado(estadoSolicitud);
        solicitud.agregarEstado(estadoSolicitud);

        return toResponse(solicitud);
    }

    @Override
    public SolicitudResponse update(Long idSolicitud, SolicitudRequest request) {

        validateRequest(request);

        Solicitud solicitud = this.getSolicitud(idSolicitud);

        TipoSolicitud tipoSolicitud = this.getTipoSolicitud(request.tipoSolicitud());
        TipoPlazoSolicitud tipoPlazoSolicitud = this.getPlazo(request.plazo());

        solicitud.setTipoSolicitud(tipoSolicitud);
        solicitud.setTipoPlazoSolicitud(tipoPlazoSolicitud);

        solicitudRepository.save(solicitud);

        return toResponse(solicitud);
    }

    @Override
    public ColeccionSolicitudesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        List<SolicitudResponse> solicitudes = solicitudRepository.findAll(fechaInicio, fechaFin)
                                                .stream()
                                                .map(this::toResponse)
                                                .toList();
        return new ColeccionSolicitudesResponse(fechaInicio, fechaFin, solicitudes);
    }
    @Override
    public SolicitudResponse findByID(Long idSolicitud) {
        Solicitud solicitud = this.getSolicitud(idSolicitud);
        return toResponse(solicitud);
    }
    @Override
    public SolicitudResponse findOrCreate(SolicitudRequest solicitudRequest) {
        SolicitudResponse subcategoria = this.findByID(solicitudRequest.idSolicitud());
        return subcategoria == null? create(solicitudRequest) : subcategoria;
    }
    @Override
    public SolicitudesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        EstadoSolicitud estadoSolicitud = this.getEstadoSolicitud(estado);
        List<SolicitudResponse> solicitudes = solicitudRepository.findByEstado(estadoSolicitud.name(), fechaInicio, fechaFin)
                                                .stream()
                                                .map(this::toResponse)
                                                .toList();
        return new SolicitudesSegunEstadoResponse(
                estado,
                fechaInicio,
                fechaFin,
                solicitudes
        );
    }
    @Override
    public SolicitudesSegunPlazoResponse findByPlazo(String plazo, LocalDate fechaInicio, LocalDate fechaFin) {
        TipoPlazoSolicitud plazoSolicitud = this.getPlazo(plazo);
        List<SolicitudResponse> solicitudes = solicitudRepository.findByPlazo(plazoSolicitud.name(), fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new SolicitudesSegunPlazoResponse(
                plazo,
                fechaInicio,
                fechaFin,
                solicitudes
        );
    }
    @Override
    public SolicitudesSegunTipoResponse findByTipo(String tipo, LocalDate fechaInicio, LocalDate fechaFin) {
        TipoSolicitud tipoSolicitud = this.getTipoSolicitud(tipo);
        List<SolicitudResponse> solicitudes = solicitudRepository.findByTipo(tipoSolicitud.name(), fechaInicio, fechaFin)
                                                .stream()
                                                .map(this::toResponse)
                                                .toList();
        return new SolicitudesSegunTipoResponse(
                tipo,
                fechaInicio,
                fechaFin,
                solicitudes
        );
    }
    @Override
    public SolicitudesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin) {
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadBeneficiaria(idEntidadBeneficiaria);
        List<SolicitudResponse> solicitudes = solicitudRepository.findByEntidadBeneficiaria(entidadBeneficiaria.getId(), fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new SolicitudesSegunEntidadBeneficiariaResponse(
                idEntidadBeneficiaria,
                entidadBeneficiaria.getRazonSocial(),
                fechaInicio,
                fechaFin,
                solicitudes
        );
    }
    @Override
    public NecesidadesSegunSolicitudResponse findNecesidades(Long idSolicitud) {
        Solicitud solicitud = solicitudRepository.findByID(idSolicitud);
        return necesidadService.findBySolicitud(solicitud.getId());
    }
    @Override
    public void delete(Long idSolicitud) {
        necesidadService.deleteBySolicitud(idSolicitud);
        solicitudRepository.delete(idSolicitud);
    }
    @Override
    public void deleteByEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        this.findByEntidadBeneficiaria(idEntidadBeneficiaria, null, null)
                .solicitudes()
                .stream()
                .map(SolicitudResponse::idSolicitud)
                .forEach(this::delete);
    }
    @Override
    public CambioEstadoSolicitudResponse cambioEstadoSolicitud(Long idSolicitud, CambioEstadoSolicitudRequest request) {
        this.validateRequest(request);
        Solicitud solicitud = this.getSolicitud(idSolicitud);
        EstadoSolicitud proximoEstado = this.getEstado(request.estado());
        if (!solicitud.getEstadoSolicitud().puedeTransicionarA(proximoEstado)) {
            throw new ConflictException("No se puede transicionar del estado " + solicitud.getEstadoSolicitud() + " al estado " + proximoEstado);
        }
        LocalDateTime timestamp = LocalDateTime.now();
        ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud nuevoEstado = new ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud(
                null,
                solicitud.getId(),
                timestamp,
                proximoEstado,
                request.descripcionEstado()
        );
        nuevoEstado = solicitudRepository.actualizarEstado(nuevoEstado);

        return new CambioEstadoSolicitudResponse(
                nuevoEstado.getId(),
                solicitud.getId(),
                nuevoEstado.getEstadoSolicitud().name(),
                nuevoEstado.getDescripcion(),
                timestamp,
                this.getHistorialEstadosSolicitud(solicitud.getId())
        );
    }

    @Override
    public EstadoSolicitudResponse getEstadoActualSolicitud(Long idSolicitud) {
        Solicitud solicitud = this.getSolicitud(idSolicitud);
        ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud estado = solicitud.getHistorialEstados().peek();
        return new EstadoSolicitudResponse(
                solicitud.getId(),
                estado.getId(),
                estado.getTimestamp(),
                estado.getEstadoSolicitud().name(),
                estado.getDescripcion()
        );
    }

    @Override
    public HistorialEstadoSolicitudResponse getHistorialEstadosSolicitud(Long idSolicitud) {
        Solicitud solicitud = this.getSolicitud(idSolicitud);
        return this.toResponse(solicitud.getId(), solicitud.getHistorialEstados());
    }

    @Override
    public CambioPlazoSolicitudResponse cambioPlazoSolicitud(Long idSolicitud, CambioPlazoSolicitudRequest request) {
        this.validateRequest(request);
        Solicitud solicitud = this.getSolicitud(idSolicitud);
        TipoPlazoSolicitud plazo = this.getPlazo(request.plazo());
        solicitud.setTipoPlazoSolicitud(plazo);
        solicitudRepository.save(solicitud);
        return new CambioPlazoSolicitudResponse(
                idSolicitud,
                plazo.name()
        );
    }
    @Override
    public CambioTipoSolicitudResponse cambioTipoSolicitud(Long idSolicitud, CambioTipoSolicitudRequest request) {
        this.validateRequest(request);
        Solicitud solicitud = this.getSolicitud(idSolicitud);
        TipoSolicitud tipo = this.getTipoSolicitud(request.tipo());
        solicitud.setTipoSolicitud(tipo);
        solicitudRepository.save(solicitud);
        return new CambioTipoSolicitudResponse(
                idSolicitud,
                tipo.name()
        );
    }
}
