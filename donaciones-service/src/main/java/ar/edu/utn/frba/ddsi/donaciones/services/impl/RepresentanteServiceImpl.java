package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.UpdateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RepresentanteServiceImpl implements RepresentanteService {
    private final ContactoHandler contactoHandler;
    private final RepresentanteRepository representanteRepository;
    @Override
    public RepresentanteResponse crearRepresentante(CreateRepresentanteRequest request) {
        validateCreateRequest(request);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        Representante representante = new Representante(request.nombre(), contactos);
        representanteRepository.save(representante);
        return toResponse(representante);
    }
    @Override
    public RepresentanteResponse toResponse(Representante representante) {
        return new RepresentanteResponse(representante.getId(),
                representante.getNombre(),
                representante.getContactos()[TipoContactoEnum.TELEFONO.ordinal()].getContacto(),
                representante.getContactos()[TipoContactoEnum.MAIL.ordinal()].getContacto(),
                representante.getContactos()[TipoContactoEnum.WHATSAPP.ordinal()].getContacto());
    }

    @Override
    public List<RepresentanteResponse> findAll() {
        return representanteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public RepresentanteResponse findByID(Long id) {
        return toResponse(getRepresentanteOrThrow(id));
    }

    @Override
    public RepresentanteResponse actualizarRepresentante(Long id, UpdateRepresentanteRequest request) {
        validateUpdateRequest(request);
        Representante representante = getRepresentanteOrThrow(id);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        representante.actualizar(request, contactos);
        return toResponse(representante);
    }

    @Override
    public void deleteByID(Long id) {
        Representante representante = getRepresentanteOrThrow(id);
        representanteRepository.delete(representante);
    }

    @Override
    public void validateCreateRequest(CreateRepresentanteRequest request) {
        if(request == null) throw new BusinessException("El body del Representante no debe ser nulo");
        validateCommonFields(request.nombre(), request.telefono(), request.mail(), request.whatsapp());
    }
    @Override
    public void validateUpdateRequest(UpdateRepresentanteRequest request) {
        if(request == null) throw new BusinessException("El body del Representante no debe ser nulo");
        validateCommonFields(request.nombre(), request.telefono(), request.mail(), request.whatsapp());
    }
    private void validateCommonFields(String nombre, String telefono, String mail, String whatsapp) {
        if(nombre == null) throw new BusinessException("El nombre del Representante no debe ser nulo");
        if(telefono == null && mail == null && whatsapp == null) throw new BusinessException("El Representante debe proveer al menos un medio de contacto");
    }
    private Representante getRepresentanteOrThrow(Long id) {
        return representanteRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró el Representante con ID " + id));
    }
}
