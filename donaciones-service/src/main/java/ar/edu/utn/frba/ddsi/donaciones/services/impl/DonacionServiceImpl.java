package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.update.UpdateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.*;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
        return null;
    }

    @Override
    public DonacionResponse actualizarDonacion(Long idDonacion, UpdateDonacionRequest request) {
        return null;
    }

    @Override
    public List<DonacionResponse> findAll() {
        return donacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DonacionResponse findByID(Long idDonacion) {
        return null;
    }

    @Override
    public void deleteByID(Long idDonacion) {

    }

    @Override
    public DonacionResponse create(CreateDonacionRequest request) {
        validateCreateRequest(request);
        Donante donante = getDonanteOrThrow(request.idDonante());
        //List<ItemDonacion> itemsDonados = getItemsDonacionOrThrow(request.idsItemDonacion());
        //validateItemsDonados(request, itemsDonados);
        //Donacion donacion = new Donacion(donante, request.fechaDonacion(), request.descripcion(), itemsDonados);
        //donacionRepository.save(donacion);
        //return toResponse(donacion);
        //TODO FIX
        return null;
    }
    @Override
    public void validateCreateRequest(CreateDonacionRequest request) {
        if(request == null) throw new BusinessException("El body de la Donacion no debe ser nulo");
        if(request.idDonante() == null) throw new BusinessException("El ID del Donante no debe ser nulo");
        if(request.idsItemDonacion() == null || request.idsItemDonacion().isEmpty()) throw new BusinessException("La Donacion debe contener Items");
        if(request.idsItemDonacion().stream().anyMatch(Objects::isNull)) throw new BusinessException("El ID del Item Donado no debe ser nulo");
        if(request.descripcion() == null || request.descripcion().isBlank()) throw new BusinessException("La descripción de la Donacion no debe ser nula");
    }
    private void validateItemsDonados(CreateDonacionRequest request, List<ItemDonacion> itemsDonados) {
        if(request.idsItemDonacion().size() != itemsDonados.size()) throw new ConflictException("Los Items Donados y los IDs no coinciden");
    }
    private Donacion getDonacionOrThrow(Long id) {
        return donacionRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró Donacion con el ID " + id));
    }
    private Donante getDonanteOrThrow(Long id) {
        return donanteRepository.findByID(id).orElseThrow(() -> new ResourceNotFoundException("No se encontró Donante con el ID " + id));
    }
    /*
    private List<ItemDonacion> getItemsDonacionOrThrow(List<Long> ids) {
        return itemDonacionRepository.findByIDs(ids).orElseThrow(() -> new ResourceNotFoundException("No se encontraron Items Donados para la Donacion"));
    }*/
    @Override
    public DonacionResponse toResponse(Donacion donacion) {
        return new DonacionResponse(
          donacion.getId(),
          donacion.getDonante().getId(),
          donacion.getFecha(),
          donacion.getDescripcion(),
          donacion.getItemsDonacion().stream().map(ItemDonacion::getId).toList()
        );
    }
}
