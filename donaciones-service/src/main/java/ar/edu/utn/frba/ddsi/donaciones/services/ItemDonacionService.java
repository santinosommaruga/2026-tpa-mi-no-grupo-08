package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.create.CreateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.estado.UpdateEstadoItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.update.UpdateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;

import java.util.List;

public interface ItemDonacionService {
    ItemDonacionResponse crearItemDonacion(CreateItemDonacionRequest request);
    ItemDonacionResponse actualizarItemDonacion(Long idItemDonacion, UpdateItemDonacionRequest request);
    List<ItemDonacionResponse> findAll();
    ItemDonacionResponse findByID(Long idItemDonacion);
    void deleteByID(Long idItemDonacion);
    ItemDonacionResponse toResponse(ItemDonacion itemDonacion);

    ItemDonacionResponse actualizarEstadoItemDonacion(Long idItemDonacion, UpdateEstadoItemDonacionRequest request);
}
