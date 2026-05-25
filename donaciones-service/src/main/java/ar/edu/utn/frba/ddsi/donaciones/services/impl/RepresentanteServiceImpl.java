package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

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
    public void validateCreateRequest(CreateRepresentanteRequest request) {
        if(request == null) throw new BusinessException("El body del Representante no debe ser nulo");
        if(request.nombre() == null) throw new BusinessException("El nombre del Representante no debe ser nulo");
        if(request.telefono() == null && request.mail() == null && request.whatsapp() == null) throw new BusinessException("El Representante debe proveer al menos un medio de contacto");
    }
}
