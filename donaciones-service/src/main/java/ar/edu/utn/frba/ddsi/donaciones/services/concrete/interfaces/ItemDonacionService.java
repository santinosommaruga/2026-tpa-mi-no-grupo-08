package ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.EstadoItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;

public interface ItemDonacionService extends GenericService<ItemDonacion, ItemDonacionRequest, ItemDonacionResponse> {
    ItemDonacionResponse updateEstadoItemDonacion(Long idItemDonacion, EstadoItemDonacionRequest request);
    void deleteByDonacionId(Long idDonacion);
}
