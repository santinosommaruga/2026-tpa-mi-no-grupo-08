package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.ColeccionSolicitudesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.CambioEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.estadoXsolicitud.SolicitudesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.estado.solicitudXestado.EstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.historial.HistorialEstadoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.CambioPlazoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.plazo.SolicitudesSegunPlazoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.CambioTipoSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.data.tipo.SolicitudesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.*;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SolicitudService;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class SolicitudServiceImpl implements SolicitudService {

    /*private final SolicitudRepository solicitudRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final NecesidadRepository itemNecesidadRepository;
    private final BienRepository bienRepository;*/

    @Override
    public SolicitudResponse create(SolicitudRequest request) {
        return null;
    }

    @Override
    public SolicitudResponse update(Long idSolicitud, SolicitudRequest request) {
        return null;
    }

    @Override
    public ColeccionSolicitudesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return null;
    }

    @Override
    public SolicitudResponse findByID(Long idSolicitud) {
        return null;
    }

    @Override
    public SolicitudesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        return null;
    }

    @Override
    public SolicitudesSegunPlazoResponse findByPlazo(String plazo) {
        return null;
    }

    @Override
    public SolicitudesSegunTipoResponse findByTipo(String tipo) {
        return null;
    }

    @Override
    public SolicitudesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin) {
        return null;
    }

    @Override
    public NecesidadesSegunSolicitudResponse findNecesidades(Long id) {
        return null;
    }

    @Override
    public void delete(Long idSolicitud) {

    }

    @Override
    public CambioEstadoSolicitudResponse cambioEstadoSolicitud(Long idSolicitud, CambioEstadoSolicitudRequest request) {
        return null;
    }

    @Override
    public EstadoSolicitudResponse getEstadoSolicitud(Long idSolicitud) {
        return null;
    }

    @Override
    public HistorialEstadoSolicitudResponse getHistorialEstadosSolicitud(Long idSolicitud) {
        return null;
    }

    @Override
    public CambioPlazoSolicitudResponse cambioPlazoSolicitud(Long idSolicitud, CambioPlazoSolicitudRequest request) {
        return null;
    }

    @Override
    public CambioTipoSolicitudResponse cambioTipoSolicitud(Long idSolicitud, CambioTipoSolicitudRequest request) {
        return null;
    }

    @Override
    public SolicitudResponse toResponse(Solicitud solicitud) {
        return null;
    }

    /*@Override
    public SolicitudResponse create(SolicitudRequest request) {
        return null;
        validateRequest(request);
        EntidadBeneficiaria entidadBeneficiaria = getEntidadBeneficiariaOrThrow(request.getIdEntidadBeneficiaria());
        PlazoSolicitud plazoSolicitud = EnumHandler.getEnumValueOrThrow(PlazoSolicitud.class, request.getPlazo());
        TipoSolicitud tipoSolicitud = EnumHandler.getEnumValueOrThrow(TipoSolicitud.class, request.getTipoSolicitud());
        Solicitud solicitud = new Solicitud(null, entidadBeneficiaria, LocalDate.now(), EstadoSolicitud.PENDIENTE, tipoSolicitud, plazoSolicitud);
        Solicitud solicitudPersistida = solicitudRepository.save(solicitud);

        TODO: CORREGIR EN BASE AL NUEVO MODELO
        if (request.getNecesidades() != null) {
            request.getNecesidades().forEach(necesidad_request -> {
                Bien bien = bienRepository.findOrCreate(necesidad_request.bien()); // Buscamos o creamos el bien
                Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, necesidad_request.unidad());
                Necesidad nuevoItem = new Necesidad(bien.getId(), solicitudPersistida.getId(), necesidad_request.cantidad(), unidad);
                itemNecesidadRepository.save(nuevoItem);
            });
        }
        //return toResponse(solicitudPersistida);
    }
    @Override
    public SolicitudResponse update(Long idSolicitud, SolicitudRequest request) {
        return null;
        

        //TODO: CORREGIR
        validateRequest(request);
        Solicitud solicitud = solicitudRepository.findByID(idSolicitud);

        TipoSolicitud tipoSolicitud = EnumHandler.getEnumValueOrThrow(TipoSolicitud.class, request.getTipoSolicitud());
        PlazoSolicitud plazoSolicitud = EnumHandler.getEnumValueOrThrow(PlazoSolicitud.class, request.getPlazo());
        EstadoSolicitud estado = EnumHandler.getEnumValueOrThrow(EstadoSolicitud.class, request.getEstado());
        solicitud.setEstadoSolicitud(estado);
        solicitud.setTipoSolicitud(tipoSolicitud);
        solicitud.setPlazoSolicitud(plazoSolicitud);
        solicitudRepository.save(solicitud);

        return toResponse(solicitud);
    }

    @Override
    public SolicitudResponse toResponse(Solicitud solicitud) {
        return null;
        
        TODO: CORREGIR EN BASE AL NUEVO MODELO
        List<Necesidad> itemsDeLaSolicitud = itemNecesidadRepository.findBySolicitudId(solicitud.getId());
        List<NecesidadResponse> necesidadesDto = itemsDeLaSolicitud.stream()
                .map(item -> new NecesidadResponse(
                        item.getId(),
                        solicitud.getId(),
                        item.getIdBien(),
                        item.getCantidad(),
                        item.getUnidad().name()
                ))
                .toList();
        return new SolicitudResponse(
                solicitud.getId(),
                solicitud.getEntidadSolicitante().getId(),
                necesidadesDto,
                solicitud.getEstadoSolicitud().name(),
                solicitud.getTipoSolicitud().name(),
                solicitud.getFechaRegistro(),
                solicitud.getPlazoSolicitud().name()
        );
    }
    @Override
    public List<SolicitudResponse> findAll() {
        return solicitudRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public SolicitudResponse findByID(Long idSolicitud) {
        return toResponse(solicitudRepository.findByID(idSolicitud));
    }

    @Override
    public void delete(Long idSolicitud) {
        itemNecesidadRepository.deleteBySolicitudId(idSolicitud);
        solicitudRepository.delete(idSolicitud);
    }

    private EntidadBeneficiaria getEntidadBeneficiariaOrThrow(Long idEntidadBeneficiaria) {
        if(idEntidadBeneficiaria == null) throw new BusinessException("La solicitud no contiene una entidad beneficiaria");
        return entidadBeneficiariaRepository.findByID(idEntidadBeneficiaria);
    }

    private void validateRequest(SolicitudRequest request) {
        
        //TODO: CORREGIR
        if(request == null) throw new BusinessException("El body de la Solicitud no debe ser nulo");
        if(request.getTipoSolicitud() == null || request.getTipoSolicitud().isEmpty()) throw new BusinessException("El tipo de Solicitud no debe ser nulo");
        if(request.getPlazo() == null || request.getPlazo().isEmpty()) throw new BusinessException("El plazo de la Solicitud no debe ser nulo");
    }

    @Override
    public List<Long> findByIDEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        return solicitudRepository.findByIdEntidadBeneficiaria(idEntidadBeneficiaria);
    }*/
}
