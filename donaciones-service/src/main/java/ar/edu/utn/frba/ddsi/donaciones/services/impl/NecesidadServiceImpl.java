package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.ColeccionNecesidadesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.CambioEstadoNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.CambioEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.estadoXNecesidad.NecesidadesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.necesidadXestado.EstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NecesidadService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class NecesidadServiceImpl implements NecesidadService {
    /*private final NecesidadRepository necesidadRepository;
private final SolicitudRepository solicitudRepository;
private final BienRepository bienRepository;*/
    @Override
    public NecesidadResponse create(NecesidadRequest request) {
        return null;
    }

    @Override
    public NecesidadResponse update(Long idNecesidad, NecesidadRequest request) {
        return null;
    }

    @Override
    public ColeccionNecesidadesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        return null;
    }

    @Override
    public NecesidadResponse findByID(Long id) {
        return null;
    }

    @Override
    public NecesidadesSegunSolicitudResponse findBySolicitud(Long idSolicitud) {
        return null;
    }

    @Override
    public NecesidadesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        return null;
    }

    @Override
    public NecesidadesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin) {
        return null;
    }

    @Override
    public void delete(Long id) {

    }

    @Override
    public CambioEstadoNecesidadResponse cambioEstadoNecesidad(Long idNecesidad, CambioEstadoNecesidadRequest request) {
        return null;
    }

    @Override
    public EstadoNecesidadResponse getEstadoNecesidad(Long idNecesidad) {
        return null;
    }

    @Override
    public HistorialEstadoNecesidadResponse getHistorialEstadosNecesidad(Long idNecesidad) {
        return null;
    }

    @Override
    public NecesidadResponse toResponse(Necesidad domain) {
        return null;
    }
    /*@Override
    public NecesidadResponse create(NecesidadRequest request) {
        return null;
        
        TODO: CORREGIR EN BASE AL NUEVO MODELO
        validateRequest(request);
        Bien bien = bienRepository.findOrCreate(request.bien());
        Solicitud solicitud = solicitudRepository.findByID(request.idSolicitud());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.unidad());
        Necesidad necesidad = new Necesidad(
                bien.getId(),
                solicitud.getId(),
                request.cantidad(),
                unidad
        );
        return toResponse(necesidad);
    }
    private void validateRequest(NecesidadRequest request) {
        
        TODO: CORREGIR
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        if(request.bien() == null) throw new BusinessException("La necesidad debe contener un bien");
        if(request.cantidad() <= 0) throw new BusinessException("La necesidad debe tener una cantidad superior a 0");

    }
    @Override
    public NecesidadResponse toResponse(Necesidad necesidad) {
        return null;
        
        TODO: CORREGIR EN BASE AL NUEVO MODELO
        return new NecesidadResponse(
                necesidad.getId(),
                necesidad.getIdSolicitud(),
                necesidad.getIdBien(),
                necesidad.getCantidad(),
                necesidad.getUnidad().name());
    }
    @Override
    public List<NecesidadResponse> findAll() {
        return necesidadRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Override
    public NecesidadResponse findByID(Long id) {
        return toResponse(necesidadRepository.findByID(id));
    }
    @Override
    public NecesidadResponse update(Long id, NecesidadRequest request) {
        return null;
        
        TODO: CORREGIR EN BASE AL NUEVO MODELO
        validateRequest(request);
        Necesidad necesidad = necesidadRepository.findByID(id);
        Bien bien = bienRepository.findOrCreate(request.bien());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.unidad());
        necesidad.setIdBien(bien.getId());
        necesidad.setUnidad(unidad);
        necesidad.setCantidad(request.cantidad());
        return toResponse(necesidad);
    }
    @Override
    public void delete(Long id) {
        necesidadRepository.delete(id);
    }

    @Override
    public List<NecesidadResponse> findBySolicitud(Long idSolicitud) {
        if (idSolicitud == null) {
            throw new BusinessException("El ID de la Solicitud no puede ser nulo");
        }
        List<Necesidad> itemsNecesidad = necesidadRepository.findBySolicitudId(idSolicitud);
        return itemsNecesidad.stream()
                .map(this::toResponse)
                .toList();
    }*/
}
