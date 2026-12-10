package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.ColeccionEntidadesBeneficiariasResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.TipoRepresentado;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SolicitudService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {

    private static final Logger log = LoggerFactory.getLogger(EntidadBeneficiariaServiceImpl.class);

    private final RepresentanteService representanteService;
    private final SolicitudService solicitudService;

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;

    public EntidadBeneficiariaServiceImpl(
            RepresentanteService representanteService,
            @Lazy SolicitudService solicitudService,
            EntidadBeneficiariaRepository entidadBeneficiariaRepository
    ) {
        this.representanteService = representanteService;
        this.solicitudService = solicitudService;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    }

    private void validateRequest(EntidadBeneficiariaRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.direccion() == null || request.direccion().isEmpty()) throw new BusinessException("La Entidad Beneficiaria debe tener una direccion");
        if(request.razonSocial() == null || request.razonSocial().isEmpty()) throw new BusinessException("La Entidad Beneficiaria debe tener un nombre");
        if((request.telefono() == null || request.telefono().isEmpty()) && (request.representantes() == null || request.representantes().isEmpty())) throw new BusinessException("La Entidad Beneficiaria debe tener al menos un medio de contacto");
        if(request.latitud() != null && (request.latitud() < -90 || request.latitud() > 90)) throw new BusinessException("La latitud de la Entidad Beneficiaria debe estar entre -90 y 90");
        if(request.longitud() != null && (request.longitud() < -180 || request.longitud() > 180)) throw new BusinessException("La longitud de la Entidad Beneficiaria debe estar entre -180 y 180");
    }

    @Override
    public EntidadBeneficiaria getEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaRepository.findByID(idEntidadBeneficiaria);
        if(entidadBeneficiaria == null) throw new ResourceNotFoundException("La Entidad Beneficiaria con id " + idEntidadBeneficiaria + " no se encuentra en el repositorio");
        return entidadBeneficiaria;
    }

    @Override
    public EntidadBeneficiaria getEntidadBeneficiaria(EntidadBeneficiariaRequest entidadBeneficiariaRequest) {
        EntidadBeneficiariaResponse entidadBeneficiariaResponse = this.findOrCreate(entidadBeneficiariaRequest);
        return entidadBeneficiariaRepository.findByID(entidadBeneficiariaResponse.idEntidadBeneficiaria());
    }

    @Override
    public EntidadBeneficiariaResponse create(EntidadBeneficiariaRequest request) {
        validateRequest(request);

        EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria(
                null,
                request.razonSocial(),
                request.direccion(),
                request.telefono(),
                request.latitud(),
                request.longitud(),
                new ArrayList<>()
        );

        entidadBeneficiaria = entidadBeneficiariaRepository.save(entidadBeneficiaria);

        if (request.representantes() != null && !request.representantes().isEmpty()) {
            try {
                List<RepresentanteResponse> representantesResponse = representanteService.createOrUpdate(
                        entidadBeneficiaria.getId(),
                        TipoRepresentado.ENTIDAD_BENEFICIARIA.name(),
                        request.representantes()
                );
                List<Representante> representantes = representantesResponse.stream()
                        .map(r -> representanteService.getRepresentante(r.idRepresentante()))
                        .toList();
                entidadBeneficiaria.getRepresentantes().addAll(representantes);
                entidadBeneficiaria = entidadBeneficiariaRepository.save(entidadBeneficiaria);
            } catch (Exception e) {
                log.warn("Aviso al asociar representantes a EntidadBeneficiaria {}: {}", entidadBeneficiaria.getId(), e.getMessage());
            }
        }

        return toResponse(entidadBeneficiaria);
    }

    @Override
    public EntidadBeneficiariaResponse update(Long idEntidadBeneficiaria, EntidadBeneficiariaRequest request) {
        validateRequest(request);

        EntidadBeneficiaria entidadBeneficiaria = this.getEntidadBeneficiaria(idEntidadBeneficiaria);

        entidadBeneficiaria.setRazonSocial(request.razonSocial());
        entidadBeneficiaria.setDireccion(request.direccion());
        entidadBeneficiaria.setTelefono(request.telefono());
        entidadBeneficiaria.setLatitud(request.latitud());
        entidadBeneficiaria.setLongitud(request.longitud());

        if (request.representantes() != null && !request.representantes().isEmpty()) {
            try {
                representanteService.deleteByRepresentado(entidadBeneficiaria.getId(), TipoRepresentado.ENTIDAD_BENEFICIARIA.name(), request.representantes());
                List<RepresentanteResponse> representantesResponse = representanteService.createOrUpdate(entidadBeneficiaria.getId(), TipoRepresentado.ENTIDAD_BENEFICIARIA.name(), request.representantes());
                List<Representante> representantes = representantesResponse.stream()
                        .map(r -> representanteService.getRepresentante(r.idRepresentante()))
                        .toList();
                if (entidadBeneficiaria.getRepresentantes() != null) {
                    entidadBeneficiaria.getRepresentantes().clear();
                    entidadBeneficiaria.getRepresentantes().addAll(representantes);
                } else {
                    entidadBeneficiaria.setRepresentantes(representantes);
                }
            } catch (Exception e) {
                log.warn("Aviso al actualizar representantes de EntidadBeneficiaria {}: {}", idEntidadBeneficiaria, e.getMessage());
            }
        }

        entidadBeneficiaria = entidadBeneficiariaRepository.save(entidadBeneficiaria);
        return toResponse(entidadBeneficiaria);
    }

    @Override
    public ColeccionEntidadesBeneficiariasResponse findAll() {
        List<EntidadBeneficiariaResponse> entidadesBeneficiarias = entidadBeneficiariaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
        return new ColeccionEntidadesBeneficiariasResponse(entidadesBeneficiarias);
    }

    @Override
    public EntidadBeneficiariaResponse findByID(Long idEntidadBeneficiaria) {
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaRepository.findByID(idEntidadBeneficiaria);
        return toResponse(entidadBeneficiaria);
    }

    @Override
    public EntidadBeneficiariaResponse findOrCreate(EntidadBeneficiariaRequest entidadBeneficiariaRequest) {
        if (entidadBeneficiariaRequest == null) return null;
        if (entidadBeneficiariaRequest.idEntidadBeneficiaria() == null) {
            return create(entidadBeneficiariaRequest);
        }
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaRepository.findByID(entidadBeneficiariaRequest.idEntidadBeneficiaria());
        return entidadBeneficiaria != null ? toResponse(entidadBeneficiaria) : create(entidadBeneficiariaRequest);
    }

    @Override
    public SolicitudesSegunEntidadBeneficiariaResponse findSolicitudes(Long idEntidadBeneficiaria, LocalDate fechaInicio, LocalDate fechaFin) {
        return solicitudService.findByEntidadBeneficiaria(idEntidadBeneficiaria, fechaInicio, fechaFin);
    }

    @Override
    public RepresentantesSegunEntidadBeneficiariaResponse findRepresentantes(Long idEntidadBeneficiaria) {
        return representanteService.findByEntidadBeneficiaria(idEntidadBeneficiaria);
    }

    @Override
    public void delete(Long idEntidadBeneficiaria) {
        representanteService.deleteByRepresentado(idEntidadBeneficiaria, TipoRepresentado.ENTIDAD_BENEFICIARIA.name());
        solicitudService.deleteByEntidadBeneficiaria(idEntidadBeneficiaria);
        entidadBeneficiariaRepository.delete(idEntidadBeneficiaria);
    }

    @Override
    public EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria) {
        if (entidadBeneficiaria == null) return null;
        List<RepresentanteResponse> reps = null;
        try {
            if (entidadBeneficiaria.getRepresentantes() != null && !entidadBeneficiaria.getRepresentantes().isEmpty()) {
                reps = representanteService.toResponse(entidadBeneficiaria.getRepresentantes());
            }
        } catch (Exception e) {
            log.warn("Aviso al obtener representantes de la entidad {}: {}", entidadBeneficiaria.getId(), e.getMessage());
            reps = List.of();
        }

        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                entidadBeneficiaria.getRazonSocial(),
                entidadBeneficiaria.getDireccion(),
                entidadBeneficiaria.getTelefono(),
                entidadBeneficiaria.getLatitud(),
                entidadBeneficiaria.getLongitud(),
                reps
        );
    }
}
