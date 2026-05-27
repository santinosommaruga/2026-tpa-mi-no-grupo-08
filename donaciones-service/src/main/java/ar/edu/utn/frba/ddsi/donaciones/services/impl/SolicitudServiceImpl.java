package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.CreateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.UpdateSolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Plazo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.SolicitudService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class SolicitudServiceImpl implements SolicitudService {
    private final SolicitudRepository solicitudRepository;
    private final NecesidadRepository necesidadRepository;
    @Override
    public SolicitudResponse crearSolicitud(CreateSolicitudRequest request) {
        validateCreateRequest(request);
        List<ItemNecesidad> necesidades = getNecesidadesOrThrow(request.necesidades());
        Plazo plazo = getPlazoOrThrow(request.plazo());
        TipoSolicitud tipoSolicitud = getTipoSolicitudOrThrow(request.tipoSolicitud());
        SolicitudNecesidad solicitud = new SolicitudNecesidad(necesidades, tipoSolicitud, plazo);
        solicitudRepository.save(solicitud);
        return toResponse(solicitud);
    }
    private List<ItemNecesidad> getNecesidadesOrThrow(List<Long> necesidades_ids) {
        if(necesidades_ids == null || necesidades_ids.isEmpty()) return new ArrayList<>();
        List<ItemNecesidad> necesidades = new ArrayList<>();
        necesidades_ids.forEach(id ->
        {
            ItemNecesidad necesidad = necesidadRepository.findByID(id);
            necesidades.add(necesidad);
        });
        return necesidades;
    }
    private Plazo getPlazoOrThrow(String plazo) {
        try {
            return Plazo.valueOf(plazo.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("El Plazo debe ser o SEMANAL, o MENSUAL, o QUINCENAL, o BIMESTRAL, o TRIMESTRAL, o SEMESTRAL, o ANUAL. Se obtuvo: " + plazo);
        }
    }
    private TipoSolicitud getTipoSolicitudOrThrow(String tipoSolicitud) {
        try {
            return TipoSolicitud.valueOf(tipoSolicitud.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("El Tipo de Solicitud debe ser o RECURRENTE, o EXTRAORDINARIO. Se obtuvo: " + tipoSolicitud);
        }
    }
    private void validateUpdateRequest(UpdateSolicitudRequest request) {
        if(request == null) throw new BusinessException("El body de la Solicitud no debe ser nulo");
        validateCommonFields(request.tipoSolicitud(), request.plazo());
    }
    private void validateCreateRequest(CreateSolicitudRequest request) {
        if(request == null) throw new BusinessException("El body de la Solicitud no debe ser nulo");
        validateCommonFields(request.tipoSolicitud(), request.plazo());
    }
    private void validateCommonFields(String tipoSolicitud, String plazo) {
        if(tipoSolicitud == null || tipoSolicitud.isEmpty()) throw new BusinessException("El tipo de Solicitud no debe ser nulo");
        if(plazo == null || plazo.isEmpty()) throw new BusinessException("El tipo de Solicitud no debe ser nulo");

    }
    @Override
    public SolicitudResponse actualizarSolicitud(Long idSolicitud, UpdateSolicitudRequest request) {
        validateUpdateRequest(request);
        List<ItemNecesidad> necesidades = getNecesidadesOrThrow(request.necesidades());
        SolicitudNecesidad solicitud = solicitudRepository.findByID(idSolicitud);
        TipoSolicitud tipoSolicitud = getTipoSolicitudOrThrow(request.tipoSolicitud());
        Plazo plazo = getPlazoOrThrow(request.plazo());
        solicitud.actualizar(tipoSolicitud, plazo, necesidades);
        return toResponse(solicitud);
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
    public void deleteByID(Long idSolicitud) {
        solicitudRepository.delete(idSolicitud);
    }

    @Override
    public SolicitudResponse toResponse(SolicitudNecesidad solicitud) {
        List<Long> necesidades = solicitud.getNecesidades().stream().map(ItemNecesidad::getId).toList();
        return new SolicitudResponse(
                solicitud.getId(),
                solicitud.getTipoSolicitud().name(),
                solicitud.getPlazo().name(),
                necesidades,
                solicitud.getFechaRegistro()
        );
    }
}
