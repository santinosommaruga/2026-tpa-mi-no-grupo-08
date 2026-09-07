package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.EstadoItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;

import java.util.List;

public interface ItemDonacionService{
    ItemDonacionResponse create(ItemDonacionRequest request);
    ItemDonacionResponse update(Long id, ItemDonacionRequest request);
    List<ItemDonacionResponse> findAll();
    ItemDonacionResponse findByID(Long id);
    void delete(Long id);
    ItemDonacionResponse toResponse(ItemDonacion domain);
    ItemDonacionResponse updateEstadoItemDonacion(Long idItemDonacion, EstadoItemDonacionRequest request);
    void deleteByDonacionId(Long idDonacion);
}
