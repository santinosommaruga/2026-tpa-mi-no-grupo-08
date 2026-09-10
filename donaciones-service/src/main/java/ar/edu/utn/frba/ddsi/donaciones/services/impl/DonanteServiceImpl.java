package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.humano.DonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.tipo.DonantesSegunTipoJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.tipo.DonantesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.DonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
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
    /*private final ContactoHandler contactoHandler;
    private final ImportadorDonantesUtil importadorDonantesUtil;
    private final DonanteRequestValidator requestValidator;
    private final DonanteRepository donanteRepository;
    private final RepresentanteRepository representanteRepository;
    private final RepresentanteService representanteService;*/

    @Override
    public DonanteResponse create(DonanteRequest request) {
        return null;
    }

    @Override
    public DonanteResponse update(Long id, DonanteRequest request) {
        return null;
    }

    @Override
    public List<DonanteResponse> findAll() {
        return List.of();
    }

    @Override
    public DonanteResponse findByID(Long id) {
        return null;
    }

    @Override
    public DonantesSegunTipoResponse findByTipo(String tipo) {
        return null;
    }

    @Override
    public DonantesSegunTipoJuridicoResponse findByTipoJuridico(String tipo) {
        return null;
    }

    @Override
    public DonacionesSegunDonanteResponse findDonaciones(Long idDonante) {
        return null;
    }

    @Override
    public DonacionesSegmentadasSegunDonanteResponse findDonacionesSegmentadas(Long idDonante) {
        return null;
    }

    @Override
    public RepresentantesSegunDonanteResponse findRepresentantes(Long idDonante) {
        return null;
    }

    @Override
    public void delete(Long id) {

    }

    @Override
    public DonanteResponse toResponse(Donante donante) {
        return null;
    }

    @Override
    public ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request) {
        return null;
    }

    @Override
    public ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada) {
        return null;
    }

    @Override
    public DonanteResponse create(DonanteJuridicoRequest request) {
        return null;
    }

    @Override
    public DonanteResponse create(DonanteHumanoRequest request) {
        return null;
    }

    @Override
    public DonanteResponse update(Long id, DonanteJuridicoRequest request) {
        return null;
    }

    @Override
    public DonanteResponse update(Long id, DonanteHumanoRequest request) {
        return null;
    }

/*
    @Override
    public DonanteResponse create(DonanteHumanoRequest request) {
        return null;
//TODO IMPLEMENTAR UN SOLO DONANTE
        requestValidator.validateCreateRequest(request);
        PersonaHumana humano = new PersonaHumanaBuilder()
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
        donanteRepository.save(humano);
        return toResponse(humano);
    }
    @Override
    public DonanteResponse create(DonanteJuridicoRequest request) {
        return null;
        
//TODO IMPLEMENTAR UN SOLO DONANTE
        requestValidator.validateCreateRequest(request);
        Set<Representante> representantesDominio = this.getRepresentantesDominio(request.representantes());
        PersonaJuridica juridico = new PersonaJuridicaBuilder()
                .conRazonSocial(request.nombre())
                .conTipoJuridico(request.tipoJuridico())
                .conCUIL(request.cuil())
                .conContacto(TipoContactoEnum.TELEFONO, request.telefono())
                .conContacto(TipoContactoEnum.MAIL, request.mail())
                .conContacto(TipoContactoEnum.WHATSAPP, request.whatsapp())
                .conRubro(request.rubro())
                .conContactoPreferido(request.tipoContactoPreferido())
                .conRepresentantes(representantesDominio)
                .build();
        donanteRepository.save(juridico);
        return toResponse(juridico);
    }
    private Set<Representante> getRepresentantesDominio(List<RepresentanteRequest> representanteRequests) {
        return null;

        
        TODO: CORREGIR
        if (representanteRequests == null || representanteRequests.isEmpty()) return new HashSet<>();
        Set<Representante> representantesDominio = new HashSet<>();
        representanteRequests.forEach(request -> {
            RepresentanteResponse representanteResponse = (request.id() == null)
                    ? representanteService.create(request)
                    : representanteService.findByID(request.id());

            representantesDominio.add(representanteRepository.findByID(representanteResponse.id()));
        });
        return representantesDominio;
    }
    @Override
    public ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada) {
        return new ImportacionDonantesResponse(pathArchivo, cantidadImportada);
    }
    @Override
    public DonanteResponse create(DonanteRequest donanteRequest) {
        return null;
        
        //TODO IMPLEMENTAR UN SOLO DONANTE
        return switch (donanteRequest) {
            case DonanteHumanoRequest humano -> create(humano);
            case DonanteJuridicoRequest juridico -> create(juridico);
            default -> throw new BusinessException("El Donante no es ni Humano ni Jurídico");
        };
    }

    @Override
    public DonanteResponse update(Long id, DonanteRequest donanteRequest) {
        return null;
        
        //TODO IMPLEMENTAR UN SOLO DONANTE
        return switch (donanteRequest) {
            case DonanteHumanoRequest humano -> update(id, humano);
            case DonanteJuridicoRequest juridico -> update(id, juridico);
            default -> throw new BusinessException("El Donante no es ni Humano ni Jurídico");
        };
    }
    @Override
    public DonanteResponse toResponse(Donante donante) {
        return null;
        //TODO IMPLEMENTAR UN SOLO DONANTE
        
        return switch (donante) {
            case PersonaHumana humano -> toResponse(humano);
            case PersonaJuridica juridico -> toResponse(juridico);
            default -> throw new BusinessException("El Donante no es ni Humano ni Jurídico");
        };
    }
    @Override
    public DonanteResponse toResponse(PersonaHumana humano) {
        return null;
        //TODO IMPLEMENTAR UN SOLO DONANTE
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
        return null;
        //TODO IMPLEMENTAR UN SOLO DONANTE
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
                contactos[TipoContactoEnum.MAIL.ordinal()] != null ? contactos[TipoContactoEnum.MAIL.ordinal()].getContacto() : null,
                contactos[TipoContactoEnum.WHATSAPP.ordinal()] != null ? contactos[TipoContactoEnum.WHATSAPP.ordinal()].getContacto() : null
        );
    }
    @Override
    public DonanteResponse update(Long id, DonanteHumanoRequest request) {
        return null;
        //TODO IMPLEMENTAR UN SOLO DONANTE
        requestValidator.validateUpdateRequest(request);
        PersonaHumana humano = (PersonaHumana) donanteRepository.findByID(id);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        humano.setNombre(request.nombre());
        humano.setFechaDeNacimiento(request.fechaDeNacimiento());
        humano.setNumeroDocumento(Utils.formatearDNICuil(request.numeroDocumento()));
        humano.setGenero(request.genero());
        humano.setDireccion(request.direccion());
        humano.setMediosDeContacto(contactos);
        donanteRepository.save(humano);
        return toResponse(humano);
    }
    @Override
    public DonanteResponse update(Long idDonante, DonanteJuridicoRequest request) {
        return null;
        //TODO IMPLEMENTAR UN SOLO DONANTE
        requestValidator.validateUpdateRequest(request);
        PersonaJuridica juridico = (PersonaJuridica) donanteRepository.findByID(idDonante);
        Contacto[] contactos = contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp());
        Set<Representante> representantesDominio = this.getRepresentantesDominio(request.representantes());
        TipoJuridico tipoJuridico = request.tipoJuridico() != null ? EnumHandler.getEnumValueOrThrow(TipoJuridico.class, request.tipoJuridico()) : null;
        juridico.setNombre(request.nombre());
        juridico.setCuil(Utils.formatearDNICuil(request.cuil()));
        juridico.setTipo(tipoJuridico);
        juridico.setRubro(request.rubro());
        juridico.setMediosDeContacto(contactos);
        juridico.setRepresentantes(representantesDominio);
        donanteRepository.save(juridico);
        return toResponse(juridico);
    }
    @Override
    public List<DonanteResponse> findAll(String tipo)
    {
        return (tipo == null || tipo.isEmpty()) ?
                donanteRepository.findAll().stream().map(this::toResponse).toList() :
                donanteRepository.findByTipo(tipo).stream().map(this::toResponse).toList();
    }



    @Override
    public List<DonanteResponse> findAll() {
        return List.of();
    }

    @Override
    public DonanteResponse findByID(Long id) {
        return null;
        // TODO: IMPLEMENTAR CON UN SOLO DONANTE
        Donante donante = donanteRepository.findByID(id);
        switch(donante) {
            case PersonaHumana humano : return toResponse(humano);
            case PersonaJuridica juridico: return toResponse(juridico);
            default: throw new ConflictException("El Donante encontrado no es Juridico ni Humano");
        }
    }
    @Override
    public void delete(Long id) {
        donanteRepository.delete(id);
    }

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
    }*/
}
