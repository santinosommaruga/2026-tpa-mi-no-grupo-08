package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update.UpdateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;
    private final ItemDonacionRepository itemDonacionRepository;
    private final BienRepository bienRepository;
    @Override
    public DonacionResponse crearDonacion(CreateDonacionRequest request) {
        validateCreateRequest(request);
        Donante donante = donanteRepository.findByID(request.idDonante());
        List<ItemDonacion> itemsDonados = getItemsDonacionOrThrow(request.donaciones());
        Donacion donacion = new Donacion(donante, request.fecha(), request.descripcion(), itemsDonados);
        donacionRepository.save(donacion);
        return toResponse(donacion);
    }
    @Override
    public DonacionResponse actualizarDonacion(Long idDonacion, UpdateDonacionRequest request) {
        validateUpdateRequest(request);
        Donacion donacion = donacionRepository.findByID(idDonacion);
        List<ItemDonacion> itemsDonados = getItemsDonacionOrThrow(request.donaciones());
        Donante donante = donanteRepository.findByID(request.idDonante());
        donacion.actualizar(request, itemsDonados, donante);
        return toResponse(donacion);
    }
    public void validateCreateRequest(CreateDonacionRequest request) {
        if(request == null) throw new BusinessException("El body de la Donacion no debe ser nulo");
        validateCommonFields(request.idDonante(), request.donaciones());
    }
    public void validateUpdateRequest(UpdateDonacionRequest request) {
        if(request == null) throw new BusinessException("El body de la Donacion no debe ser nulo");
        validateCommonFields(request.idDonante(), request.donaciones());
    }
    public void validateCommonFields(Long idDonante, List<Long> donaciones) {
        if(idDonante == null) throw new BusinessException("El ID del Donante no debe ser nulo");
        if(donaciones == null || donaciones.isEmpty()) throw new BusinessException("La Donacion debe contener Items");
        if(donaciones.stream().anyMatch(Objects::isNull)) throw new BusinessException("El ID del Item Donado no debe ser nulo");
    }
    @Override
    public List<DonacionResponse> findAll() {
        return donacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DonacionResponse findByID(Long idDonacion) {
        return toResponse(donacionRepository.findByID(idDonacion));
    }

    @Override
    public void deleteByID(Long idDonacion) {
        donacionRepository.delete(idDonacion);
    }
    private List<ItemDonacion> getItemsDonacionOrThrow(List<Long> donaciones) {
        if(donaciones == null || donaciones.isEmpty()) return new ArrayList<>();
        List<ItemDonacion> itemsDonacion = new ArrayList<>();
        donaciones.forEach(id ->
        {
            ItemDonacion itemDonacion = getItemDonacionOrThrow(id);
            itemsDonacion.add(itemDonacion);
        });
        return itemsDonacion;
    }
    private ItemDonacion getItemDonacionOrThrow(Long idItemDonacion) {
        return itemDonacionRepository.findByID(idItemDonacion);
    }
    @Override
    public DonacionResponse toResponse(Donacion donacion) {
        List<Long> idsItemsDonados = donacion.getItemsDonacion().stream().map(ItemDonacion::getId).toList();
        return new DonacionResponse(
          donacion.getId(),
          donacion.getDonante().getId(),
          donacion.getFecha(),
          donacion.getDescripcion(),
          idsItemsDonados
        );
    }
}
