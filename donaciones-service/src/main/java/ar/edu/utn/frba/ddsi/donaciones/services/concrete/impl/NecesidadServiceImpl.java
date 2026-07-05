package ar.edu.utn.frba.ddsi.donaciones.services.concrete.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.NecesidadService;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class NecesidadServiceImpl implements NecesidadService {
    private final NecesidadRepository necesidadRepository;
    private final SolicitudRepository solicitudRepository;
    private final BienRepository bienRepository;
    @Override
    public NecesidadResponse create(NecesidadRequest request) {
        validateRequest(request);
        Bien bien = bienRepository.findOrCreate(request.bien());
        SolicitudNecesidad solicitud = solicitudRepository.findByID(request.idSolicitud());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.unidad());
        ItemNecesidad itemNecesidad = new ItemNecesidad(
                bien.getId(),
                solicitud.getId(),
                request.cantidad(),
                unidad
        );
        return toResponse(itemNecesidad);
    }
    private void validateRequest(NecesidadRequest request) {
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        if(request.bien() == null) throw new BusinessException("La necesidad debe contener un bien");
        if(request.cantidad() <= 0) throw new BusinessException("La necesidad debe tener una cantidad superior a 0");

    }
    @Override
    public NecesidadResponse toResponse(ItemNecesidad necesidad) {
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
        validateRequest(request);
        ItemNecesidad necesidad = necesidadRepository.findByID(id);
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
    public List<NecesidadResponse> findByIDSolicitud(Long idSolicitud) {
        if (idSolicitud == null) {
            throw new BusinessException("El ID de la Solicitud no puede ser nulo");
        }
        List<ItemNecesidad> itemsNecesidad = necesidadRepository.findBySolicitudId(idSolicitud);
        return itemsNecesidad.stream()
                .map(this::toResponse)
                .toList();
    }
}
