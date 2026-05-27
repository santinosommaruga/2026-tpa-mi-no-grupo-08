package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.CreateEntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.UpdateEntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final SolicitudRepository solicitudRepository;
    private final RepresentanteRepository representanteRepository;

    @Override
    public EntidadBeneficiariaResponse crearEntidadBeneficiaria(CreateEntidadBeneficiariaRequest request) {
        validateCreateRequest(request);
        List<SolicitudNecesidad> solicitudes = getSolicitudesOrThrow(request.solicitudes());
        List<Representante> representantes = getRepresentantesOrThrow(request.representantes());
        EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria(
                request.razonSocial(),
                request.direccion(),
                representantes,
                solicitudes
        );
        return toResponse(entidadBeneficiaria);
    }
    @Override
    public List<EntidadBeneficiariaResponse> findAll() {
        return entidadBeneficiariaRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Override
    public EntidadBeneficiariaResponse findByID(Long idEntidadBeneficiaria) {
        return toResponse(getEntidadBeneficiariaOrThrow(idEntidadBeneficiaria));
    }
    @Override
    public EntidadBeneficiariaResponse actualizarEntidadBeneficiaria(Long idEntidadBeneficiaria, UpdateEntidadBeneficiariaRequest request) {
        validateUpdateRequest(request);
        EntidadBeneficiaria entidadBeneficiaria = getEntidadBeneficiariaOrThrow(idEntidadBeneficiaria);
        List<Representante> representantes = getRepresentantesOrThrow(request.representantes());
        List<SolicitudNecesidad> solicitudes = getSolicitudesOrThrow(request.solicitudes());
        entidadBeneficiaria.actualizar(request, representantes, solicitudes);
        return toResponse(entidadBeneficiaria);
    }
    @Override
    public void deleteByID(Long idEntidadBeneficiaria) {
        EntidadBeneficiaria entidadBeneficiaria = getEntidadBeneficiariaOrThrow(idEntidadBeneficiaria);
        entidadBeneficiariaRepository.delete(entidadBeneficiaria);
    }
    @Override
    public EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria) {
        List<Long> representantes = entidadBeneficiaria.getRepresentantes().stream().map(Representante::getId).toList();
        List<Long> solicitudes = entidadBeneficiaria.getSolicitudes().stream().map(SolicitudNecesidad::getId).toList();
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                entidadBeneficiaria.getRazonSocial(),
                entidadBeneficiaria.getDireccion(),
                representantes,
                solicitudes
        );
    }

    private EntidadBeneficiaria getEntidadBeneficiariaOrThrow(Long id) {
        return entidadBeneficiariaRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró la Entidad Beneficiaria con ID " + id));
    }
    private void validateCreateRequest(CreateEntidadBeneficiariaRequest request) {
        if(request == null) throw new BusinessException("El body de la Entidad Beneficiaria no debe ser nulo");
        validateCommonFields(request.razonSocial(), request.direccion());
    }
    private void validateUpdateRequest(UpdateEntidadBeneficiariaRequest request) {
        if(request == null) throw new BusinessException("El body de la Entidad Beneficiaria no debe ser nulo");
        validateCommonFields(request.razonSocial(), request.direccion());
    }
    private void validateCommonFields(String razonSocial, String direccion) {
        if(razonSocial == null || razonSocial.isEmpty()) throw new BusinessException("El nombre de la Entidad Beneficiaria no debe ser nulo");
        if(direccion == null || direccion.isEmpty()) throw new BusinessException("La direccion de la Entidad Beneficiaria no debe ser nula");
    }
    // TODO: ESTO DEBERIA SER UN SET, NO UNA LIST. POR LO MENOS EN EL DONANTE JURIDICO ES ASI.
    private List<Representante> getRepresentantesOrThrow(List<Long> idsRepresentantes) {
        if(idsRepresentantes == null || idsRepresentantes.isEmpty()) return new ArrayList<>();
        Set<Representante> representantes = new HashSet<>();
        idsRepresentantes.forEach(id ->
        {
            Representante representante = representanteRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró el Representante con id " + id));
            representantes.add(representante);
        });
        return representantes.stream().toList();
    }
    private List<SolicitudNecesidad> getSolicitudesOrThrow(List<Long> solicitudes_ids) {
        if(solicitudes_ids == null || solicitudes_ids.isEmpty()) return new ArrayList<>();
        List<SolicitudNecesidad> solicitudes = new ArrayList<>();
        solicitudes_ids.forEach(id ->
        {
            SolicitudNecesidad solicitud = solicitudRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró la Solicitud con el id " + id));
            solicitudes.add(solicitud);
        });
        return solicitudes;
    }
}
