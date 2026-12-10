package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.*;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.TipoRepresentado;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RepresentanteServiceImpl implements RepresentanteService {

    private final ContactoHandler contactoHandler;
    private final RepresentanteRepository representanteRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final DonanteRepository donanteRepository;

    public RepresentanteServiceImpl(ContactoHandler contactoHandler,
                                    RepresentanteRepository representanteRepository,
                                    @Lazy EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                                    @Lazy DonanteRepository donanteRepository) {
        this.contactoHandler = contactoHandler;
        this.representanteRepository = representanteRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.donanteRepository = donanteRepository;
    }

    @Override
    public Representante getRepresentante(Long idRepresentante) {
        Representante representante = representanteRepository.findByID(idRepresentante);
        if (representante == null) {
            throw new ResourceNotFoundException("El representante con id " + idRepresentante + " no se encuentra en el repositorio");
        }
        return representante;
    }

    @Override
    public Representante getRepresentante(RepresentanteRequest representanteRequest) {
        RepresentanteResponse representanteResponse = this.findOrCreate(representanteRequest);
        return representanteRepository.findByID(representanteResponse.idRepresentante());
    }

    private TipoRepresentado getTipoRepresentado(String tipo) {
        if (tipo == null || tipo.isBlank()) return TipoRepresentado.ENTIDAD_BENEFICIARIA;
        return EnumHandler.getEnumValueOrThrow(TipoRepresentado.class, tipo);
    }

    private void validateRequest(RepresentanteRequest request) {
        if (request == null) throw new BusinessException("El body del Representante no debe ser nulo");
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new BusinessException("El nombre del Representante no debe ser nulo");
        }

        // Auto-sincronizar whatsapp con telefono si whatsapp viene vacío
        String tel = request.getTelefono() != null ? request.getTelefono().trim() : "";
        String wsp = request.getWhatsapp() != null ? request.getWhatsapp().trim() : "";
        if (wsp.isEmpty() && !tel.isEmpty()) {
            wsp = tel;
            request.setWhatsapp(tel);
        } else if (tel.isEmpty() && !wsp.isEmpty()) {
            tel = wsp;
            request.setTelefono(wsp);
        }

        if (tel.isEmpty() && (request.getMail() == null || request.getMail().isBlank())) {
            throw new BusinessException("El Representante debe proveer al menos un medio de contacto (teléfono o mail)");
        }
        if (request.getIdRepresentado() == null) {
            throw new BusinessException("El Representante debe tener un ID a quien representar");
        }
    }

    private List<Contacto> getContactos(String tipoContactoPreferido, String mail, String telefono, String whatsapp) {
        return contactoHandler.getContactosOrThrow(tipoContactoPreferido, mail, telefono, whatsapp);
    }

    @Override
    @Transactional
    public RepresentanteResponse create(RepresentanteRequest request) {
        this.validateRequest(request);

        String tel = request.getTelefono() != null ? request.getTelefono().trim() : "";
        String wsp = request.getWhatsapp() != null ? request.getWhatsapp().trim() : "";
        if (wsp.isEmpty() && !tel.isEmpty()) wsp = tel;
        else if (tel.isEmpty() && !wsp.isEmpty()) tel = wsp;

        List<Contacto> contactos = this.getContactos(request.getTipoContactoPreferido(), request.getMail(), tel, wsp);
        TipoRepresentado tipoRepresentado = this.getTipoRepresentado(request.getTipoRepresentado());

        Representante representante = new Representante(
                null,
                request.getIdRepresentado(),
                tipoRepresentado,
                request.getNombre(),
                contactos
        );

        representante = representanteRepository.save(representante);

        // Vincular el Representante guardado en la colección de la Entidad o Donante para persistir la clave foránea en la DB
        if (tipoRepresentado == TipoRepresentado.ENTIDAD_BENEFICIARIA && request.getIdRepresentado() != null) {
            EntidadBeneficiaria eb = entidadBeneficiariaRepository.findByID(request.getIdRepresentado());
            if (eb != null) {
                if (eb.getRepresentantes() == null) eb.setRepresentantes(new ArrayList<>());
                if (!eb.getRepresentantes().contains(representante)) {
                    eb.getRepresentantes().add(representante);
                }
                entidadBeneficiariaRepository.save(eb);
            }
        } else if (tipoRepresentado == TipoRepresentado.DONANTE_JURIDICO && request.getIdRepresentado() != null) {
            Donante d = donanteRepository.findByID(request.getIdRepresentado());
            if (d != null) {
                if (d.getRepresentantes() == null) d.setRepresentantes(new ArrayList<>());
                if (!d.getRepresentantes().contains(representante)) {
                    d.getRepresentantes().add(representante);
                }
                donanteRepository.save(d);
            }
        }

        return toResponse(representante, request.getIdRepresentado(), tipoRepresentado);
    }

    @Override
    @Transactional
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
    @Transactional
    public RepresentanteResponse update(Long idRepresentante, RepresentanteRequest request) {
        Representante representante = this.getRepresentante(idRepresentante);
        this.validateRequest(request);

        String tel = request.getTelefono() != null ? request.getTelefono().trim() : "";
        String wsp = request.getWhatsapp() != null ? request.getWhatsapp().trim() : "";
        if (wsp.isEmpty() && !tel.isEmpty()) wsp = tel;
        else if (tel.isEmpty() && !wsp.isEmpty()) tel = wsp;

        List<Contacto> contactos = this.getContactos(request.getTipoContactoPreferido(), request.getMail(), tel, wsp);
        representante.setNombre(request.getNombre());

        // Modificar colección sin reemplazar la referencia manejada por Hibernate (evita error de orphanRemoval)
        if (representante.getContactos() == null) {
            representante.setContactos(new ArrayList<>());
        } else {
            representante.getContactos().clear();
        }
        representante.getContactos().addAll(contactos);

        representante = representanteRepository.save(representante);

        TipoRepresentado tipo = request.getTipoRepresentado() != null
                ? getTipoRepresentado(request.getTipoRepresentado())
                : TipoRepresentado.ENTIDAD_BENEFICIARIA;

        return toResponse(representante, request.getIdRepresentado(), tipo);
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
        if (representanteRequest == null) return null;
        if (representanteRequest.getIdRepresentante() == null) {
            return create(representanteRequest);
        }
        Representante representante = representanteRepository.findByID(representanteRequest.getIdRepresentante());
        return representante != null ? toResponse(representante) : create(representanteRequest);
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
        switch (tipoRepresentado) {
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
        switch (tipoRepresentado) {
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
        return representantes.stream()
                .map(this::toResponse)
                .toList();
    }
}
