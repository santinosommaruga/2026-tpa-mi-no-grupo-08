package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.create.CreateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.update.UpdateItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ItemDonacionServiceImpl implements ItemDonacionService {
    private final ItemDonacionRepository itemDonacionRepository;

    @Override
    public ItemDonacionResponse crearItemDonacion(CreateItemDonacionRequest request) {
        return null;
    }

    @Override
    public ItemDonacionResponse actualizarItemDonacion(Long idItemDonacion, UpdateItemDonacionRequest request) {
        return null;
    }

    @Override
    public List<ItemDonacionResponse> findAll() {
        return List.of();
    }

    @Override
    public ItemDonacionResponse findByID(Long idItemDonacion) {
        return null;
    }

    @Override
    public void deleteByID(Long idItemDonacion) {

    }

    @Override
    public ItemDonacionResponse toResponse(ItemDonacion temDonacion) {
        return null;
    }
}
