package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ColeccionItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;


import java.util.List;

public interface ItemDonacionService {
    ItemDonacionResponse create(ItemDonacionRequest request);
    ItemDonacionResponse update(Long id, ItemDonacionRequest request);
    ColeccionItemDonacionResponse findAll();
    ItemDonacionResponse findByID(Long id);
    ColeccionItemDonacionResponse findByBien(Long idBien);
    ItemDonacion getOrCreate(ItemDonacionRequest request);
    List<ItemDonacion> getOrCreateList(List<ItemDonacionRequest> requests);
    ItemDonacion getItemDonacion(Long id);
    List<ItemDonacion> getItemsDonacion(List<Long> ids);
    void delete(Long id);
    ItemDonacionResponse toResponse(ItemDonacion item);
    ColeccionItemDonacionResponse toResponse(List<ItemDonacion> items);
}