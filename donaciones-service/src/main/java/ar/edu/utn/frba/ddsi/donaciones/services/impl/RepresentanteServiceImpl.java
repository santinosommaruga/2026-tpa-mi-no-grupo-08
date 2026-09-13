package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.*;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.TipoRepresentado;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class RepresentanteServiceImpl implements RepresentanteService {
    private final ContactoHandler contactoHandler;
    private final RepresentanteRepository representanteRepository;

    @Override
    public Representante getRepresentante(Long idRepresentante) {
        Representante representante = representanteRepository.findByID(idRepresentante);
        if(representante == null) throw new ResourceNotFoundException("El representante con idSolicitud " + idRepresentante + " no se encuentra en el repositorio");
        return representante;
    }
    @Override
    public Representante getRepresentante(RepresentanteRequest representanteRequest) {
        RepresentanteResponse representanteResponse = this.findOrCreate(representanteRequest);
        List<Contacto> contactos = this.getContactos(
                representanteResponse.tipoContactoPreferido(),
                representanteResponse.mail(),
                representanteResponse.telefono(),
                representanteResponse.whatsapp()
        );
        TipoRepresentado tipoRepresentado = this.getTipoRepresentado(representanteResponse.tipoRepresentado());

        return new Representante(
                representanteResponse.idRepresentante(),
                representanteResponse.idRepresentado(),
                tipoRepresentado,
                representanteResponse.nombre(),
                contactos
        );
    }
    private TipoRepresentado getTipoRepresentado(String tipo) {
        return EnumHandler.getEnumValueOrThrow(TipoRepresentado.class, tipo);
    }

    private void validateRequest(RepresentanteRequest request) {
        if(request == null) throw new BusinessException("El body del Representante no debe ser nulo");
        if(request.getNombre() == null) throw new BusinessException("El nombre del Representante no debe ser nulo");
        if((request.getTelefono() == null || request.getTelefono().isEmpty()) && (request.getMail() == null || request.getMail().isEmpty()) && (request.getWhatsapp() == null || request.getWhatsapp().isEmpty())) throw new BusinessException("El Representante debe proveer al menos un medio de contacto");
        if(request.getIdRepresentado() == null) throw new BusinessException("El Representante debe tener un ID a quien representar");
        if(request.getTipoRepresentado() == null || request.getTipoRepresentado().isEmpty()) throw new BusinessException("El Representante debe tener un tipo a quien representa");
    }
    private List<Contacto> getContactos(String tipoContactoPreferido, String mail, String telefono, String whatsapp) {
        return contactoHandler.getContactosOrThrow(tipoContactoPreferido, mail, telefono, whatsapp);
    }
    @Override
    public RepresentanteResponse create(RepresentanteRequest request) {
        this.validateRequest(request);
        List<Contacto> contactos = this.getContactos(request.getTipoContactoPreferido(), request.getMail(), request.getTelefono(), request.getWhatsapp());
        TipoRepresentado tipoRepresentado = this.getTipoRepresentado(request.getTipoRepresentado());
        Representante representante = new Representante(
                null,
                request.getIdRepresentado(),
                tipoRepresentado,
                request.getNombre(),
                contactos);
        representanteRepository.save(representante);
        return toResponse(representante);
    }
    @Override
    public List<RepresentanteResponse> createOrUpdate(Long idRepresentado, String tipoRepresentado, List<RepresentanteRequest> representantesRequest) {
        return representantesRequest.stream()
                .map(representanteRequest -> this.asignarRepresentado(
                        idRepresentado,
                        tipoRepresentado,
                        representanteRequest
                ))
                .toList();
    }
    @Override
    public RepresentanteResponse update(Long idRepresentante, RepresentanteRequest request) {
        Representante representante = this.getRepresentante(idRepresentante);
        this.validateRequest(request);
        List<Contacto> contactos = this.getContactos(request.getTipoContactoPreferido(), request.getMail(), request.getTelefono(), request.getWhatsapp());
        representante.setNombre(request.getNombre());
        representante.setContactos(contactos);
        representanteRepository.save(representante);
        return toResponse(representante);
    }
    @Override
    public ColeccionRepresentantesResponse findAll() {
        List<RepresentanteResponse> representantes = representanteRepository.findAll().stream().map(this::toResponse).toList();
        return new ColeccionRepresentantesResponse(representantes);
    }
    @Override
    public RepresentanteResponse findByID(Long idRepresentante) {
        Representante representante = this.getRepresentante(idRepresentante);
        return toResponse(representante);
    }

    @Override
    public RepresentanteResponse findOrCreate(RepresentanteRequest representanteRequest) {
        RepresentanteResponse representanteResponse = this.findByID(representanteRequest.getIdRepresentante());
        return representanteResponse == null ? create(representanteRequest) : representanteResponse;
    }

    @Override
    public RepresentanteResponse asignarRepresentado(Long idEntidad, String tipoRepresentado, RepresentanteRequest representanteRequest) {
        representanteRequest.setIdRepresentado(idEntidad);
        representanteRequest.setTipoRepresentado(tipoRepresentado);
        return representanteRequest.getIdRepresentante() == null ? create(representanteRequest) : update(representanteRequest.getIdRepresentante(), representanteRequest);
    }

    @Override
    public RepresentantesSegunDonanteResponse findByDonante(Long idDonante) {
        List<RepresentanteResponse> representantes = representanteRepository.findByDonante(idDonante)
                .stream()
                .map(rep -> this.toResponse(rep, idDonante, TipoRepresentado.DONANTE_JURIDICO))
                .toList();

        return new RepresentantesSegunDonanteResponse(idDonante, representantes);
    }

    @Override
    public RepresentantesSegunEntidadBeneficiariaResponse findByEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        List<RepresentanteResponse> representantes = representanteRepository.findByEntidadBeneficiaria(idEntidadBeneficiaria)
                .stream()
                .map(rep -> this.toResponse(rep, idEntidadBeneficiaria, TipoRepresentado.ENTIDAD_BENEFICIARIA))
                .toList();

        return new RepresentantesSegunEntidadBeneficiariaResponse(idEntidadBeneficiaria, representantes);
    }
    @Override
    public void delete(Long idRepresentante) {
        representanteRepository.delete(idRepresentante);
    }
    @Override
    public void deleteByRepresentado(Long idRepresentado, String tipo, List<RepresentanteRequest> representantesRequest) {
        TipoRepresentado tipoRepresentado = this.getTipoRepresentado(tipo);
        List<Representante> representantes = new ArrayList<>();
        switch(tipoRepresentado) {
            case DONANTE_JURIDICO -> representantes = representanteRepository.findByDonante(idRepresentado);
            case ENTIDAD_BENEFICIARIA -> representantes = representanteRepository.findByEntidadBeneficiaria(idRepresentado);
        }
        List<Long> idsEnRequest = representantesRequest.stream()
                                .map(RepresentanteRequest::getIdRepresentante)
                                .toList();

        List<Representante> representantesAEliminar = representantes.stream()
                .filter(rep -> !idsEnRequest.contains(rep.getId()))
                .toList();

        representantesAEliminar.forEach(representante -> representanteRepository.delete(representante.getId()));
    }
    @Override
    public void deleteByRepresentado(Long idRepresentado, String tipo) {
        TipoRepresentado tipoRepresentado = this.getTipoRepresentado(tipo);
        List<Representante> representantes = new ArrayList<>();
        switch(tipoRepresentado) {
            case DONANTE_JURIDICO -> representantes = representanteRepository.findByDonante(idRepresentado);
            case ENTIDAD_BENEFICIARIA -> representantes = representanteRepository.findByEntidadBeneficiaria(idRepresentado);
        }
        representantes.forEach(representante -> representanteRepository.delete(representante.getId()));
    }
    @Override
    public RepresentanteResponse toResponse(Representante representante) {
        String tipoStr = representante.getTipoRepresentado() != null
                ? representante.getTipoRepresentado().name()
                : null;

        return new RepresentanteResponse(
                representante.getId(),
                representante.getIdRepresentado(),
                tipoStr,
                contactoHandler.getContactoPreferido(representante.getContactos()),
                representante.getNombre(),
                contactoHandler.getContacto(representante.getContactos(), TipoContactoEnum.TELEFONO),
                contactoHandler.getContacto(representante.getContactos(), TipoContactoEnum.MAIL),
                contactoHandler.getContacto(representante.getContactos(), TipoContactoEnum.WHATSAPP)
        );
    }

    public RepresentanteResponse toResponse(Representante representante, Long idRepresentado, TipoRepresentado tipo) {
        representante.setIdRepresentado(idRepresentado);
        representante.setTipoRepresentado(tipo);
        return toResponse(representante);
    }
    @Override
    public List<RepresentanteResponse> toResponse(List<Representante> representantes) {
        return representantes
                .stream()
                .map(this::toResponse)
                .toList();
    }
}
