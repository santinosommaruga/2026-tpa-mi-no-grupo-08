package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudesSegunEntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NecesidadService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.SolicitudService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
    @Override
    public EntidadBeneficiariaResponse create(EntidadBeneficiariaRequest request) {
        return null;
    }

    @Override
    public EntidadBeneficiariaResponse update(Long idEntidadBeneficiaria, EntidadBeneficiariaRequest request) {
        return null;
    }

    @Override
    public List<EntidadBeneficiariaResponse> findAll() {
        return List.of();
    }

    @Override
    public EntidadBeneficiariaResponse findByID(Long idEntidadBeneficiaria) {
        return null;
    }

    @Override
    public SolicitudesSegunEntidadBeneficiariaResponse findSolicitudes(Long idEntidadBeneficiaria) {
        return null;
    }

    @Override
    public RepresentantesSegunEntidadBeneficiariaResponse findRepresentantes(Long idEntidadBeneficiaria) {
        return null;
    }

    @Override
    public void delete(Long idEntidadBeneficiaria) {

    }

    @Override
    public EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria) {
        return null;
    }
    /*private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final RepresentanteRepository representanteRepository;

    private final RepresentanteService representanteService;
    private final SolicitudService solicitudService;
    private final NecesidadService necesidadService;*/

/*
    @Override
    public EntidadBeneficiariaResponse create(EntidadBeneficiariaRequest request) {
        // TODO: REVISAR
        return null;

        validateRequest(request);
        List<Representante> representantesDominio = this.getRepresentantesDominio(request);
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaRepository.save(new EntidadBeneficiaria(
                request.razonSocial(),
                request.direccion(),
                representantesDominio.stream().map(Representante::getId).toList()
        ));
        List<Long> idsSolicitudes = this.getIdsSolicitudes(entidadBeneficiaria, request);
        List<RepresentanteResponse> representanteResponses = entidadBeneficiaria.getRepresentantesID().stream()
                .map(representanteID -> representanteService.toResponse(representanteRepository.findByID(representanteID)))
                .toList();
        List<NecesidadResponse> necesidadesResponses = this.getNecesidades(idsSolicitudes);
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                idsSolicitudes,
                entidadBeneficiaria.getRazonSocial(),
                entidadBeneficiaria.getDireccion(),
                representanteResponses,
                necesidadesResponses
        );
    }

    private List<Representante> getRepresentantesDominio(EntidadBeneficiariaRequest request) {
        return null;
        
        todo corregir
        List<Representante> representantesDominio = new ArrayList<>();
        if (request.representantes() != null && !request.representantes().isEmpty()) {
            request.representantes().forEach(representanteRequest -> {
                RepresentanteResponse representanteResponse = representanteRequest.id() == null ? representanteService.create(representanteRequest) : representanteService.findByID(representanteRequest.id());
                representantesDominio.add(representanteRepository.findByID(representanteResponse.id()));
            });
        }
        return representantesDominio;
    }
    private List<Long> getIdsSolicitudes(EntidadBeneficiaria entidadBeneficiaria, EntidadBeneficiariaRequest request) {
        return null;

        
        //TODO: CORREGIR

        List<Long> idsSolicitudes = new ArrayList<>();
        if (request.solicitudes() != null && !request.solicitudes().isEmpty()) {
            request.solicitudes().forEach(solicitudRequest -> {
                solicitudRequest.setIdEntidadBeneficiaria(entidadBeneficiaria.getId());
                SolicitudResponse solicitudResponse = solicitudService.create(solicitudRequest);
                idsSolicitudes.add(solicitudResponse.id());
            });
        }
        return idsSolicitudes;
    }
    private List<NecesidadResponse> getNecesidades(List<Long> idsSolicitudes) {
        List<NecesidadResponse> necesidades = new ArrayList<>();
        idsSolicitudes.forEach(idSolicitud -> {
            List<NecesidadResponse> necesidadesResponses = necesidadService.findBySolicitud(idSolicitud);
            necesidades.addAll(necesidadesResponses);
        });
        return necesidades;
    }

    @Override
    public List<EntidadBeneficiariaResponse> findAll() {
        return entidadBeneficiariaRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Override
    public EntidadBeneficiariaResponse findByID(Long idEntidadBeneficiaria) {
        return toResponse(entidadBeneficiariaRepository.findByID(idEntidadBeneficiaria));
    }
    @Override
    public EntidadBeneficiariaResponse update(Long idEntidadBeneficiaria, EntidadBeneficiariaRequest request) {
        // TODO: REVISAR
        return null;

        validateRequest(request);
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaRepository.findByID(idEntidadBeneficiaria);
        List<Representante> representantesDominio = this.getRepresentantesDominio(request);
        entidadBeneficiaria.setRazonSocial(request.razonSocial());
        entidadBeneficiaria.setDireccion(request.direccion());
        entidadBeneficiaria.setRepresentantesID(representantesDominio.stream().map(Representante::getId).toList());
        entidadBeneficiariaRepository.save(entidadBeneficiaria);
        List<Long> idsSolicitudes = this.getIdsSolicitudes(entidadBeneficiaria, request);
        List<RepresentanteResponse> representanteResponses = entidadBeneficiaria.getRepresentantesID().stream()
                .map(representanteID -> representanteService.toResponse(representanteRepository.findByID(representanteID)))
                .toList();
        List<NecesidadResponse> necesidadesResponses = this.getNecesidades(idsSolicitudes);
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                idsSolicitudes,
                entidadBeneficiaria.getRazonSocial(),
                entidadBeneficiaria.getDireccion(),
                representanteResponses,
                necesidadesResponses
        );
    }
    @Override
    public void delete(Long idEntidadBeneficiaria) {
        entidadBeneficiariaRepository.delete(idEntidadBeneficiaria);
    }
    @Override
    public EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria) {
        return null;

        // TODO: REVISAR
        List<Long> idsSolicitudes = solicitudService.findByIDEntidadBeneficiaria(entidadBeneficiaria.getId());
        List<RepresentanteResponse> representanteResponses = entidadBeneficiaria.getRepresentantesID().stream()
                .map(idRepresentante -> representanteService.toResponse(representanteRepository.findByID(idRepresentante)))
                .toList();
        List<NecesidadResponse> necesidadesResponses = this.getNecesidades(idsSolicitudes);
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                idsSolicitudes,
                entidadBeneficiaria.getRazonSocial(),
                entidadBeneficiaria.getDireccion(),
                representanteResponses,
                necesidadesResponses
        );
    }
    private void validateRequest(EntidadBeneficiariaRequest request) {
        // TODO: REVISAR
        if(request == null) throw new BusinessException("El body de la Entidad Beneficiaria no debe ser nulo");
        if(request.razonSocial() == null || request.razonSocial().isEmpty()) throw new BusinessException("El nombre de la Entidad Beneficiaria no debe ser nulo");
        if(request.direccion() == null || request.direccion().isEmpty()) throw new BusinessException("La direccion de la Entidad Beneficiaria no debe ser nula");
    }*/
}
