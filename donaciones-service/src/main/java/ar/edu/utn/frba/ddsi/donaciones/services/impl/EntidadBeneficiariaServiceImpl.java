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
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {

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
        this.entidadBeneficiariaRepository= entidadBeneficiariaRepository;
    }

    private void validateRequest(EntidadBeneficiariaRequest request) {
        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.direccion() == null || request.direccion().isEmpty()) throw new BusinessException("La Entidad Beneficiaria debe tener una direccion");
        if(request.razonSocial() == null || request.razonSocial().isEmpty()) throw new BusinessException("La Entidad Beneficiaria debe tener un nombre");
        if((request.telefono() == null || request.telefono().isEmpty()) && (request.representantes() == null || request.representantes().isEmpty())) throw new BusinessException("La Entidad Beneficiaria debe tener al menos un medio de contacto");
    }

    @Override
    public EntidadBeneficiaria getEntidadBeneficiaria(Long idEntidadBeneficiaria) {
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaRepository.findByID(idEntidadBeneficiaria);
        if(entidadBeneficiaria == null) throw new ResourceNotFoundException("La Entidad Beneficiaria con idSolicitud " + idEntidadBeneficiaria + " no se encuentra en el repositorio");
        return entidadBeneficiaria;
    }
    @Override
    public EntidadBeneficiaria getEntidadBeneficiaria(EntidadBeneficiariaRequest entidadBeneficiariaRequest) {
        EntidadBeneficiariaResponse entidadBeneficiariaResponse = this.findOrCreate(entidadBeneficiariaRequest);
        List<Representante> representantes = entidadBeneficiariaResponse.representantes()
                .stream()
                .map(representanteResponse -> representanteService.getRepresentante(representanteResponse.idRepresentante()))
                .toList();
        EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria(
                entidadBeneficiariaResponse.idEntidadBeneficiaria(),
                entidadBeneficiariaResponse.razonSocial(),
                entidadBeneficiariaResponse.direccion(),
                entidadBeneficiariaResponse.telefono(),
                representantes
        );
        return entidadBeneficiaria;
    }
    @Override
    public EntidadBeneficiariaResponse create(EntidadBeneficiariaRequest request) {
        validateRequest(request);

        EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria(
                null,
                request.razonSocial(),
                request.direccion(),
                request.telefono(),
                new ArrayList<>()
        );

        entidadBeneficiaria = entidadBeneficiariaRepository.save(entidadBeneficiaria);

        List<Representante> representantes = new ArrayList<>();

        if (request.representantes() != null) {
            List<RepresentanteResponse> representantesResponse = representanteService.createOrUpdate(entidadBeneficiaria.getId(), TipoRepresentado.ENTIDAD_BENEFICIARIA.name(), request.representantes());
            representantes = representantesResponse
                    .stream()
                    .map(representanteResponse -> representanteService.getRepresentante(representanteResponse.idRepresentante()))
                    .toList();
        }

        entidadBeneficiaria.setRepresentantes(representantes);

        entidadBeneficiaria = entidadBeneficiariaRepository.save(entidadBeneficiaria);

        return toResponse(entidadBeneficiaria);
    }

    @Override
    public EntidadBeneficiariaResponse update(Long idEntidadBeneficiaria, EntidadBeneficiariaRequest request) {
        validateRequest(request);

        EntidadBeneficiaria entidadBeneficiaria = this.getEntidadBeneficiaria(idEntidadBeneficiaria);

        entidadBeneficiaria.setRazonSocial(request.razonSocial());
        entidadBeneficiaria.setDireccion(request.direccion());
        entidadBeneficiaria.setTelefono(request.telefono());

        List<Representante> representantes = new ArrayList<>();
        Long idEntidad = entidadBeneficiaria.getId();

        if (request.representantes() != null) {
            representanteService.deleteByRepresentado(entidadBeneficiaria.getId(), TipoRepresentado.ENTIDAD_BENEFICIARIA.name(), request.representantes());
            List<RepresentanteResponse> representantesResponse = representanteService.createOrUpdate(entidadBeneficiaria.getId(), TipoRepresentado.ENTIDAD_BENEFICIARIA.name(), request.representantes());
            representantes = representantesResponse
                    .stream()
                    .map(representanteResponse -> representanteService.getRepresentante(representanteResponse.idRepresentante()))
                    .toList();
        } else {
            representanteService.deleteByRepresentado(entidadBeneficiaria.getId(), TipoRepresentado.ENTIDAD_BENEFICIARIA.name());
        }

        entidadBeneficiaria.setRepresentantes(representantes);
        entidadBeneficiaria = entidadBeneficiariaRepository.save(entidadBeneficiaria);

        return toResponse(entidadBeneficiaria);
    }

    @Override
    public ColeccionEntidadesBeneficiariasResponse findAll() {
        List<EntidadBeneficiariaResponse> entidadesBeneficiarias =  entidadBeneficiariaRepository.findAll()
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
        EntidadBeneficiariaResponse entidadBeneficiariaResponse = this.findByID(entidadBeneficiariaRequest.idEntidadBeneficiaria());
        return entidadBeneficiariaResponse == null ? create(entidadBeneficiariaRequest) : entidadBeneficiariaResponse;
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
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                entidadBeneficiaria.getRazonSocial(),
                entidadBeneficiaria.getDireccion(),
                entidadBeneficiaria.getTelefono(),
                entidadBeneficiaria.getRepresentantes() != null ? representanteService.toResponse(entidadBeneficiaria.getRepresentantes()) : null
        );
    }
}
