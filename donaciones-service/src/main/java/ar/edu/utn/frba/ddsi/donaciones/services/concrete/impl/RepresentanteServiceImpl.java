package ar.edu.utn.frba.ddsi.donaciones.services.concrete.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.RepresentanteService;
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
    public RepresentanteResponse create(RepresentanteRequest request) {
        validateRequest(request);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        Representante representante = new Representante(request.nombre(), contactos);
        representanteRepository.save(representante);
        return toResponse(representante);
    }
    @Override
    public RepresentanteResponse toResponse(Representante representante) {
        return new RepresentanteResponse(
                representante.getId(),
                contactoHandler.getContactoPreferido(representante.getContactos()),
                representante.getNombre(),
                representante.getContactos()[TipoContactoEnum.TELEFONO.ordinal()].getContacto(),
                representante.getContactos()[TipoContactoEnum.MAIL.ordinal()].getContacto(),
                representante.getContactos()[TipoContactoEnum.WHATSAPP.ordinal()].getContacto()
        );
    }
    @Override
    public List<RepresentanteResponse> findAll() {
        return representanteRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Override
    public RepresentanteResponse findByID(Long id) {
        return toResponse(representanteRepository.findByID(id));
    }

    @Override
    public RepresentanteResponse update(Long id, RepresentanteRequest request) {
        validateRequest(request);
        Representante representante = representanteRepository.findByID(id);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        representante.actualizar(request, contactos);
        return toResponse(representante);
    }
    @Override
    public void delete(Long id) {
        representanteRepository.delete(id);
    }
    private void validateRequest(RepresentanteRequest request) {
        if(request == null) throw new BusinessException("El body del Representante no debe ser nulo");
        if(request.nombre() == null) throw new BusinessException("El nombre del Representante no debe ser nulo");
        if(request.telefono() == null && request.mail() == null && request.whatsapp() == null) throw new BusinessException("El Representante debe proveer al menos un medio de contacto");
    }
}
