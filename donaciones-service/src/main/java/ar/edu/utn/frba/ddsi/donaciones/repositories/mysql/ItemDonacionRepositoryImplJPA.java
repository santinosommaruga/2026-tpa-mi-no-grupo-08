package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.ItemDonacionRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class ItemDonacionRepositoryImplJPA implements ItemDonacionRepository {

    private final ItemDonacionRepositorySpringData springDataRepository;

    @Override
    public List<ItemDonacion> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public ItemDonacion findByID(Long id) {
        return springDataRepository.findById(id).orElse(null);
    }

    @Override
    public List<ItemDonacion> findByID(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(ids);
    }

    @Override
    public List<ItemDonacion> findByBien(Long idBien) {
        return springDataRepository.findByBienId(idBien);
    }

    @Override
    public ItemDonacion save(ItemDonacion itemDonacion) {
        return springDataRepository.save(itemDonacion);
    }

    @Override
    public void delete(Long id) {
        springDataRepository.deleteById(id);
    }
}