package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CreateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.UpdateNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class NecesidadServiceImpl implements NecesidadService {
    private final NecesidadRepository necesidadRepository;
    private final BienRepository bienRepository;
    @Override
    public NecesidadResponse crearNecesidad(CreateNecesidadRequest request) {
        validateCreateRequest(request);
        Bien bien = getBienOrThrow(request.idBien());
        Unidad unidad = getUnidadOrThrow(request.unidad());
        ItemNecesidad itemNecesidad = new ItemNecesidad(
                bien,
                request.cantidad(),
                unidad
        );
        return toResponse(itemNecesidad);
    }

    private Unidad getUnidadOrThrow(String unidad) {
        try {
            return Unidad.valueOf(unidad.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("La Unidad debe ser o KILOGRAMO, o GRAMO, o UNIDAD, o LITRO. Se obtuvo: " + unidad);
        }
    }

    private Bien getBienOrThrow(Long idBien) {
        return bienRepository.findByID(idBien).orElseThrow(() -> new ResourceNotFoundException("No se encontró la Necesidad con ID " + idBien));
    }

    private void validateCreateRequest(CreateNecesidadRequest request) {
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        validateCommonFields(request.idBien(), request.cantidad());
    }
    private void validateUpdateRequest(UpdateNecesidadRequest request) {
        if(request == null) throw new BusinessException("El body de la Necesidad no debe ser nulo");
        validateCommonFields(request.idBien(), request.cantidad());
    }
    private void validateCommonFields(Long idBien, int cantidad) {
        if(idBien == null) throw new BusinessException("El ID del Bien de la Necesidad no debe ser nulo");
        if(cantidad <= 0) throw new BusinessException("La necesidad debe tener una cantidad superior a 0");
    }

    @Override
    public NecesidadResponse toResponse(ItemNecesidad necesidad) {
        return new NecesidadResponse(necesidad.getId(),
                necesidad.getBien().getId(),
                necesidad.getCantidad(),
                necesidad.getUnidad().name());
    }

    @Override
    public List<NecesidadResponse> findAll() {
        return necesidadRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public NecesidadResponse findByID(Long id) {
        return toResponse(getNecesidadOrThrow(id));
    }

    @Override
    public NecesidadResponse actualizarNecesidad(Long id, UpdateNecesidadRequest request) {
        validateUpdateRequest(request);
        ItemNecesidad necesidad = getNecesidadOrThrow(id);
        Bien bien = getBienOrThrow(request.idBien());
        Unidad unidad = getUnidadOrThrow(request.unidad());
        necesidad.actualizar(bien, unidad, request.cantidad());
        return toResponse(necesidad);
    }

    @Override
    public void deleteByID(Long id) {
        ItemNecesidad solicitudNecesidad = getNecesidadOrThrow(id);
        necesidadRepository.delete(solicitudNecesidad);
    }

    private ItemNecesidad getNecesidadOrThrow(Long id) {
        return necesidadRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró la Necesidad con ID " + id));
    }

}
