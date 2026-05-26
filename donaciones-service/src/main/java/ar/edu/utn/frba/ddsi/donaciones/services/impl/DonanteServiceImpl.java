package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteHumanoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.UpdateRepresentantesToDonanteEntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumanaBuilder;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridicaBuilder;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.validator.DonanteRequestValidator;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class DonanteServiceImpl implements DonanteService {
    private final ContactoHandler contactoHandler;
    private final ImportadorDonantesUtil importadorDonantesUtil;
    private final DonanteRequestValidator requestValidator;
    private final DonanteRepository donanteRepository;
    private final RepresentanteRepository representanteRepository;

    @Override
    public DonanteResponse crearHumano(CreateDonanteHumanoRequest request) {
        requestValidator.validateCreateRequest(request);
        PersonaHumana humano = new PersonaHumanaBuilder()
                .conId(request.id())
                .conNombre(request.nombre())
                .conDocumento(request.numeroDocumento())
                .conDireccion(request.direccion())
                .conFechaNacimiento(request.fechaDeNacimiento())
                .conGenero(request.genero())
                .conContacto(TipoContactoEnum.MAIL, request.mail())
                .conContacto(TipoContactoEnum.TELEFONO, request.telefono())
                .conContacto(TipoContactoEnum.WHATSAPP, request.whatsapp())
                .conContactoPreferido(request.tipoContactoPreferido())
                .build();
        this.donanteRepository.save(humano);
        return toResponse(humano);
    }
    @Override
    public DonanteResponse crearJuridico(CreateDonanteJuridicoRequest request) {
        requestValidator.validateCreateRequest(request);
        Set<Representante> representantes = getRepresentantesOrThrow(request.representantes());
        PersonaJuridica juridico = new PersonaJuridicaBuilder()
                .conId(request.id())
                .conRazonSocial(request.nombre())
                .conTipoJuridico(request.tipoJuridico())
                .conCUIL(request.cuil())
                .conContacto(TipoContactoEnum.TELEFONO, request.telefono())
                .conContacto(TipoContactoEnum.MAIL, request.mail())
                .conContacto(TipoContactoEnum.WHATSAPP, request.whatsapp())
                .conRubro(request.rubro())
                .conContactoPreferido(request.tipoContactoPreferido())
                .conRepresentantes(representantes)
                .build();
        donanteRepository.save(juridico);
        return toResponse(juridico);
    }
    @Override
    public ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada) {
        return new ImportacionDonantesResponse(pathArchivo, cantidadImportada);
    }
    @Override
    public DonanteResponse toResponse(Donante donante) {
        if(donante instanceof PersonaHumana personaHumana) return toResponse(personaHumana);
        if(donante instanceof PersonaJuridica personaJuridica) return toResponse(personaJuridica);
        throw new BusinessException("El Donante no es ni humano ni juridico");
    }
    @Override
    public DonanteResponse toResponse(PersonaHumana humano) {
        // confio plenamente en que este array este inicializado.
        Contacto[] contactos = humano.getMediosDeContacto();
        return new DonanteHumanoResponse(
                humano.getId(),
                humano.getNombre(),
                humano.getFechaDeNacimiento(),
                humano.getNumeroDocumento(),
                humano.getGenero(),
                humano.getDireccion(),
                contactos[TipoContactoEnum.TELEFONO.ordinal()] != null ? contactos[TipoContactoEnum.TELEFONO.ordinal()].getContacto() : null,
                contactos[TipoContactoEnum.MAIL.ordinal()] != null ? contactos[TipoContactoEnum.MAIL.ordinal()].getContacto() : null,
                contactos[TipoContactoEnum.WHATSAPP.ordinal()] != null ? contactos[TipoContactoEnum.WHATSAPP.ordinal()].getContacto() : null
        );
    }
    @Override
    public DonanteResponse toResponse(PersonaJuridica juridico) {
        // aca estoy confiando plenamente en que el juridico tiene este set inicializado.
        // tmb el array de contactos.
        List<Long> idsRepresentantes = juridico.getRepresentantes().stream().map(Representante::getId).toList();
        Contacto[] contactos = juridico.getMediosDeContacto();
        return new DonanteJuridicoResponse(
                juridico.getId(),
                juridico.getNombre(),
                juridico.getCuil(),
                juridico.getTipo() != null ? juridico.getTipo().name() : null,
                juridico.getRubro(),
                idsRepresentantes,
                contactos[TipoContactoEnum.TELEFONO.ordinal()] != null ? contactos[TipoContactoEnum.TELEFONO.ordinal()].getContacto() : null,
                contactos[TipoContactoEnum.MAIL.ordinal()] != null ? juridico.getMediosDeContacto()[TipoContactoEnum.MAIL.ordinal()].getContacto(): null,
                contactos[TipoContactoEnum.WHATSAPP.ordinal()] != null ? juridico.getMediosDeContacto()[TipoContactoEnum.WHATSAPP.ordinal()].getContacto() : null);
    }
    @Override
    public DonanteResponse actualizarHumano(Long id, UpdateDonanteHumanoRequest request) {
        requestValidator.validateUpdateRequest(request);
        PersonaHumana humano = (PersonaHumana) getDonanteOrThrow(id);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        humano.actualizar(request, contactos);
        donanteRepository.save(humano);
        return toResponse(humano);
    }
    @Override
    public DonanteResponse actualizarJuridico(Long idDonante, UpdateDonanteJuridicoRequest request) {
        requestValidator.validateUpdateRequest(request);
        PersonaJuridica juridico = (PersonaJuridica) getDonanteOrThrow(idDonante);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        Set<Representante> representantes = getRepresentantesOrThrow(request.representantes());
        TipoJuridico tipoJuridico = parseTipoJuridico(request.tipoJuridico());
        juridico.actualizar(request, tipoJuridico, contactos, representantes);
        donanteRepository.save(juridico);
        return toResponse(juridico);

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

    /*@Override
    public DonanteResponse actualizarRepresentantes(Long idJuridico, UpdateRepresentantesToDonanteEntidadRequest request) {
        requestValidator.validateUpdateRepresentanteToRequest(request);
        PersonaJuridica donante = (PersonaJuridica) getDonanteOrThrow(idJuridico);
        if(request.representantes() == null) donante.

    }*/

    @Override
    public ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request) {
        requestValidator.validateImportRequest(request);
        Long cantidadMaximaRegistros = 1000L;
        Long cantidadTotalRegistros = importadorDonantesUtil.obtenerCantidadDonantes(request.path());
        List<Donante> donantes = new ArrayList<>();
        for (long cantidadDonantesCargados = 0L; cantidadDonantesCargados < cantidadTotalRegistros; cantidadDonantesCargados += cantidadMaximaRegistros) {

            donantes = importadorDonantesUtil.importarDonantes(
                    cantidadDonantesCargados,
                    cantidadMaximaRegistros,
                    request.path()
            );
            donanteRepository.saveAll(donantes);
        }
        return toResponse(request.path(), cantidadTotalRegistros);
    }

    private Donante getDonanteOrThrow(Long id) {
        return donanteRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró el donante con ID " + id));
    }
    private Set<Representante> getRepresentantesOrThrow(List<Long> idsRepresentantes) {
        if(idsRepresentantes == null || idsRepresentantes.isEmpty()) return new HashSet<>();
        Set<Representante> representantes = new HashSet<>();
        idsRepresentantes.forEach(id ->
        {
            Representante representante = representanteRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró el Representante con id " + id));
            representantes.add(representante);
        });
        return representantes;
    }
    private TipoJuridico parseTipoJuridico(String tipoJuridico) {
        if(tipoJuridico == null || tipoJuridico.isEmpty()) return null;
        try {
            return TipoJuridico.valueOf(tipoJuridico.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new ConflictException("El tipo jurídico debe ser o GUBERNAMENTAL, o EMPRESA, o ONG, o INSTITUCION. Se obtuvo: " + tipoJuridico);
        }
    }
}
