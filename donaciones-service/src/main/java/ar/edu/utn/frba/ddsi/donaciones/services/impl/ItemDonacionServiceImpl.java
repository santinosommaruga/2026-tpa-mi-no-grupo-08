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
import ar.edu.utn.frba.ddsi.donaciones.repositories.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.ItemDonacionService;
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
        Bien bien = getBienOrThrow(request.idBien());
        Unidad unidad = getUnidadOrThrow(request.unidad());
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
    private Bien getBienOrThrow(Long idBien) {
        return bienRepository.findByID(idBien).orElseThrow(() -> new ResourceNotFoundException("No se encontró la Necesidad con ID " + idBien));
    }
    @Override
    public ItemDonacionResponse actualizarItemDonacion(Long idItemDonacion, UpdateItemDonacionRequest request) {
        validateUpdateRequest(request);
        Bien bien = getBienOrThrow(request.idBien());
        Unidad unidad = getUnidadOrThrow(request.unidad());
        EstadoItemDonacion estado = getEstadoOrThrow(request.estado());
        ItemDonacion itemDonacion = getItemDonacionOrThrow(idItemDonacion);
        itemDonacion.actualizar(bien, request.cantidad(), unidad, estado);
        return toResponse(itemDonacion);
    }

    @Override
    public List<ItemDonacionResponse> findAll() {
        return itemDonacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ItemDonacionResponse findByID(Long idItemDonacion) {
        return toResponse(getItemDonacionOrThrow(idItemDonacion));
    }

    @Override
    public void deleteByID(Long idItemDonacion) {
        ItemDonacion itemDonacion = getItemDonacionOrThrow(idItemDonacion);
        itemDonacionRepository.delete(itemDonacion);
    }

    private ItemDonacion getItemDonacionOrThrow(Long idItemDonacion) {
        return itemDonacionRepository.findByID(idItemDonacion).orElseThrow(() -> new ResourceNotFoundException("No se encontró el Item Donacion con ID " + idItemDonacion));
    }
    private EstadoItemDonacion getEstadoOrThrow(String estado) {
        try {
            return EstadoItemDonacion.valueOf(estado.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("La Unidad debe ser o EN_DEPOSITO, o ASIGNADA, o EN_CAMINO, o LISTA, o ENTREGA_FALLIDA, o ENTREGADA. Se obtuvo: " + estado);
        }
    }
    private Unidad getUnidadOrThrow(String unidad) {
        try {
            return Unidad.valueOf(unidad.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("La Unidad debe ser o KILOGRAMO, o GRAMO, o UNIDAD, o LITRO. Se obtuvo: " + unidad);
        }
    }
    @Override
    public ItemDonacionResponse toResponse(ItemDonacion itemDonacion) {
        return new ItemDonacionResponse(
                itemDonacion.getId(),
                itemDonacion.getBien().getId(),
                itemDonacion.getCantidad(),
                itemDonacion.getUnidad().name()
        );
    }

    @Override
    public ItemDonacionResponse actualizarEstadoItemDonacion(Long idItemDonacion, UpdateEstadoItemDonacionRequest request) {
        validateUpdateEstadoRequest(request);
        EstadoItemDonacion estado = getEstadoOrThrow(request.estado());
        ItemDonacion itemDonacion = getItemDonacionOrThrow(idItemDonacion);
        itemDonacion.actualizarEstado(estado);
        return toResponse(itemDonacion);
    }
}
