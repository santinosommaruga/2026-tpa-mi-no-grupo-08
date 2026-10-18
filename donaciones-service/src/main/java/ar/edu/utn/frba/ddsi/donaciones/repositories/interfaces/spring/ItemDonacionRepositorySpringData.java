package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemDonacionRepositorySpringData extends JpaRepository<ItemDonacion, Long> {
    List<ItemDonacion> findByIdIn(List<Long> ids);
    List<ItemDonacion> findByBienId(Long idBien);
}
