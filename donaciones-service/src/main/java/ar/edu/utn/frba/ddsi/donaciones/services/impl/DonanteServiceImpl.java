package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteHumanoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.CreateRepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class DonanteServiceImpl implements DonanteService {
    private final ContactoHandler contactoHandler;
    private final DonanteRepository donanteRepository;
    private final RepresentanteRepository representanteRepository;

    @Override
    public void validateCreateRequest(CreateDonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.genero(), request.direccion(), request.fechaDeNacimiento(), request.telefono(), request.mail(), request.whatsapp());
    }
    @Override
    public void validateUpdateRequest(Long idDonante, UpdateDonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        if(idDonante == null) throw new ConflictException("El id del Donante no debe ser nulo al actualizar");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.genero(), request.direccion(), request.fechaDeNacimiento(), request.telefono(), request.mail(), request.whatsapp());
    }
    private void validateHumanoFields(String nombre, Long numeroDocumento, Character genero, String direccion, LocalDate fechaNacimiento, String telefono, String mail, String whatsapp) {
        validateCommonFields(nombre, telefono, mail, whatsapp);
        if(numeroDocumento == null) throw new BusinessException("El Documento del Donante no debe ser nulo");
        if(genero == null) throw new BusinessException("El Genero del Donante no debe ser nulo");
        if(direccion == null) throw new BusinessException("La Direccion del Donante no debe ser nula");
        if(fechaNacimiento == null) throw new BusinessException("La Fecha de Nacimiento del Donante no debe ser nula");
        if(Period.between(fechaNacimiento, LocalDate.now()).getYears() < 18) throw new BusinessException("El Donante debe ser mayor de edad");
    }
    @Override
    public void validateCreateRequest(CreateDonanteJuridicoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateCommonFields(request.nombre(), request.telefono(), request.mail(), request.whatsapp());
        if(request.cuil() == null) throw new BusinessException("El CUIL del Donante no debe ser nulo");
        if(request.tipoJuridico() == null) throw new BusinessException("El Tipo Juridico del Donante no debe ser nulo");
        if(request.rubro() == null) throw new BusinessException("El Rubro del Donante no debe ser nulo");
    }
    @Override
    public void validateUpdateRequest(UpdateDonanteJuridicoRequest request) {

    }

    private void validateCommonFields(String nombre, String telefono, String mail, String whatsapp) {
        if(nombre == null) throw new BusinessException("El nombre del Donante no debe ser nulo");
        if(telefono == null && mail == null && whatsapp == null) throw new BusinessException("El Donante debe proveer al menos un medio de contacto");
    }
    @Override
    public DonanteResponse crearHumano(CreateDonanteHumanoRequest request) {
        this.validateCreateRequest(request);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        PersonaHumana humano = new PersonaHumana(request.nombre(), request.fechaDeNacimiento(), request.numeroDocumento(), request.genero(), request.direccion(), contactos);
        this.donanteRepository.save(humano);
        return toResponse(humano);
    }
    @Override
    public DonanteResponse crearJuridico(CreateDonanteJuridicoRequest request) {
        validateCreateRequest(request);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        //Set<Representante> representantes = getRepresentantesOrThrow(request.idsRepresentantes());
        TipoJuridico tipoJuridico = parseTipoJuridico(request.tipoJuridico());
        PersonaJuridica juridico = new PersonaJuridica(request.nombre(), request.cuil(), tipoJuridico, request.rubro(), contactos);
        donanteRepository.save(juridico);
        return toResponse(juridico);
    }
    @Override
    public DonanteResponse toResponse(Donante donante) {
        if(donante instanceof PersonaHumana personaHumana) return toResponse(personaHumana);
        if(donante instanceof PersonaJuridica personaJuridica) return toResponse(personaJuridica);
        throw new BusinessException("El Donante no es ni humano ni juridico");
    }
    @Override
    public DonanteResponse toResponse(PersonaHumana humano) {
        return new DonanteHumanoResponse(
                humano.getId(),
                humano.getNombre(),
                humano.getFechaDeNacimiento(),
                humano.getNumeroDocumento(),
                humano.getGenero(),
                humano.getDireccion(),
                humano.getMediosDeContacto()[TipoContactoEnum.TELEFONO.ordinal()].getContacto(),
                humano.getMediosDeContacto()[TipoContactoEnum.MAIL.ordinal()].getContacto(),
                humano.getMediosDeContacto()[TipoContactoEnum.WHATSAPP.ordinal()].getContacto());
    }
    @Override
    public DonanteResponse toResponse(PersonaJuridica juridico) {
        List<Long> idsRepresentantes = juridico.getRepresentantes().stream().map(Representante::getId).toList();
        return new DonanteJuridicoResponse(
                juridico.getId(),
                juridico.getNombre(),
                juridico.getCuil(),
                juridico.getTipo().name(),
                juridico.getRubro(),
                idsRepresentantes,
                juridico.getMediosDeContacto()[TipoContactoEnum.TELEFONO.ordinal()].getContacto(),
                juridico.getMediosDeContacto()[TipoContactoEnum.MAIL.ordinal()].getContacto(),
                juridico.getMediosDeContacto()[TipoContactoEnum.WHATSAPP.ordinal()].getContacto());
    }
    @Override
    public DonanteResponse updateHumano(Long id, UpdateDonanteHumanoRequest request) {
        validateUpdateRequest(id, request);
        PersonaHumana humano = (PersonaHumana) getDonanteOrThrow(id);
        humano.setNombre(request.nombre());
        humano.setNumeroDocumento(request.numeroDocumento());
        humano.setGenero(request.genero());
        humano.setDireccion(request.direccion());
        humano.setFechaDeNacimiento(request.fechaDeNacimiento());
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        humano.setMediosDeContacto(contactos);
        donanteRepository.save(humano);
        return toResponse(humano);
    }
    @Override
    public DonanteResponse updateJuridico(UpdateDonanteJuridicoRequest request) {
        return null;
    }
    @Override
    public List<DonanteResponse> findAll(String tipo)
    {
        return donanteRepository.findAll(tipo).stream().map(this::toResponse).toList();
    }
    @Override
    public DonanteResponse findByID(Long id) {
        Donante donante = getDonanteOrThrow(id);
        switch(donante) {
            case PersonaHumana humano : return toResponse(humano);
            case PersonaJuridica juridico: return toResponse(juridico);
            default: throw new ConflictException("El Donante encontrado no es Juridico ni Humano");
        }
    }
    @Override
    public void deleteByID(Long id) {
        Donante donante = getDonanteOrThrow(id);
        donanteRepository.delete(donante);
    }
    private TipoJuridico parseTipoJuridico(String tipoJuridico) {
        try {
            return TipoJuridico.valueOf(tipoJuridico.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("El contacto Preferido debe ser o ONG, o GUBERNAMENTAL, o EMPRESA, o INSTITUCION");
        }
    }
    private Donante getDonanteOrThrow(Long id) {
        return donanteRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró el donante con ID " + id));
    }
    private Set<Representante> getRepresentantesOrThrow(List<Long> idsRepresentantes) {
        Set<Representante> representantes = new HashSet<>();
        idsRepresentantes.forEach(id ->
        {
            Representante representante = representanteRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró el Representante con id " + id));
            representantes.add(representante);
        });
        return representantes;
    }
}
