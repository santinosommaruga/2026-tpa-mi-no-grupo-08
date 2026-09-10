package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RepresentanteServiceImpl implements RepresentanteService {
    /*private final ContactoHandler contactoHandler;
    private final RepresentanteRepository representanteRepository;*/

    @Override
    public RepresentanteResponse create(RepresentanteRequest request) {
        return null;
    }

    @Override
    public RepresentanteResponse update(Long idRepresentante, RepresentanteRequest request) {
        return null;
    }

    @Override
    public List<RepresentanteResponse> findAll() {
        return List.of();
    }

    @Override
    public RepresentanteResponse findByID(Long idRepresentante) {
        return null;
    }

    @Override
    public RepresentantesSegunDonanteResponse findByDonante(Long idDonante) {
        return null;
    }

    @Override
    public RepresentantesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        return null;
    }

    @Override
    public void delete(Long id) {

    }

    @Override
    public RepresentanteResponse toResponse(Representante representante) {
        return null;
    }


    /*@Override
    public RepresentanteResponse create(RepresentanteRequest request) {
        return null;
        // TODO: REVISAR
        validateRequest(request);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        Representante representante = new Representante(request.nombre(), contactos);
        representanteRepository.save(representante);
        return toResponse(representante);
    }
    @Override
    public RepresentanteResponse toResponse(Representante representante) {
        return null;
        // TODO: REVISAR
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
        return null;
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
        // TODO: REVISAR
        if(request == null) throw new BusinessException("El body del Representante no debe ser nulo");
        if(request.nombre() == null) throw new BusinessException("El nombre del Representante no debe ser nulo");
        if(request.telefono() == null && request.mail() == null && request.whatsapp() == null) throw new BusinessException("El Representante debe proveer al menos un medio de contacto");
    }*/
}
