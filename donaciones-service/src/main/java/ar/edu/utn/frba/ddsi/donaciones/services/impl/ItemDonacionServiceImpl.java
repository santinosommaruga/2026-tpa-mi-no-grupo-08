package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.create.CreateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.estado.UpdateEstadoItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.update.UpdateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.EstadoItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.ItemDonacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ItemDonacionServiceImpl implements ItemDonacionService {
    private final ItemDonacionRepository itemDonacionRepository;
    private final BienRepository bienRepository;

    @Override
    public ItemDonacionResponse crearItemDonacion(CreateItemDonacionRequest request) {
        validateCreateRequest(request);
        Bien bien = bienRepository.findByID(request.idBien());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.unidad());
        EstadoItemDonacion estadoInicial = EstadoItemDonacion.EN_DEPOSITO;
        ItemDonacion itemDonacion = new ItemDonacion(bien, request.cantidad(), unidad, estadoInicial);
        itemDonacionRepository.save(itemDonacion);
        return toResponse(itemDonacion);
    }
    private void validateCreateRequest(CreateItemDonacionRequest request) {
        if(request == null) throw new BusinessException("El body del Item Donado no debe ser nulo");
        validateCommonFields(request.idBien(), request.cantidad());
    }
    private void validateUpdateRequest(UpdateItemDonacionRequest request) {
        if(request == null) throw new BusinessException("El body del Item Donado no debe ser nulo");
        if(request.estado() == null) throw new BusinessException("El Estado del Item Donado no debe ser nulo");
        validateCommonFields(request.idBien(), request.cantidad());
    }
    private void validateUpdateEstadoRequest(UpdateEstadoItemDonacionRequest request) {
        if(request == null) throw new BusinessException("El body del Item Donado no debe ser nulo");
        if(request.estado() == null) throw new BusinessException("El Estado del Item Donado no debe ser nulo");
    }
    private void validateCommonFields(Long idBien, int cantidad) {
        if(idBien == null) throw new BusinessException("El ID del Bien no debe ser nulo");
        if(cantidad <= 0) throw  new BusinessException("La Cantidad del Bien debe ser mayor a 0");
    }
    @Override
    public ItemDonacionResponse actualizarItemDonacion(Long idItemDonacion, UpdateItemDonacionRequest request) {
        validateUpdateRequest(request);
        Bien bien = bienRepository.findByID(request.idBien());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.unidad());
        EstadoItemDonacion estado = EnumHandler.getEnumValueOrThrow(EstadoItemDonacion.class, request.estado());
        ItemDonacion itemDonacion = itemDonacionRepository.findByID(idItemDonacion);
        itemDonacion.actualizar(bien, request.cantidad(), unidad, estado);
        return toResponse(itemDonacion);
    }

    @Override
    public List<ItemDonacionResponse> findAll() {
        return itemDonacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ItemDonacionResponse findByID(Long idItemDonacion) {
        return toResponse(itemDonacionRepository.findByID(idItemDonacion));
    }

    @Override
    public void deleteByID(Long idItemDonacion) {
        itemDonacionRepository.delete(idItemDonacion);
    }
    @Override
    public ItemDonacionResponse toResponse(ItemDonacion itemDonacion) {
        return new ItemDonacionResponse(
                itemDonacion.getId(),
                itemDonacion.getBien().getId(),
                itemDonacion.getCantidad(),
                itemDonacion.getUnidad().name(),
                itemDonacion.getEstado().name()
        );
    }

    @Override
    public ItemDonacionResponse actualizarEstadoItemDonacion(Long idItemDonacion, UpdateEstadoItemDonacionRequest request) {
        validateUpdateEstadoRequest(request);
        EstadoItemDonacion estado = EnumHandler.getEnumValueOrThrow(EstadoItemDonacion.class, request.estado());
        ItemDonacion itemDonacion = itemDonacionRepository.findByID(idItemDonacion);
        itemDonacion.actualizarEstado(estado);
        return toResponse(itemDonacion);
    }
}
