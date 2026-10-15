package ar.edu.utn.frba.ddsi.repositories.mysql;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.repositories.spring.DonacionRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class DonacionRepositoryImplJPA implements DonacionRepository {

    private final DonacionRepositorySpringData springDataRepository;

    @Override
    public List<Donacion> saveAll(List<Donacion> donaciones) {
        // Las donaciones traen el id de Donaciones, así que save() hace merge:
        // actualiza la copia si ya existe o la inserta si es nueva.
        return springDataRepository.saveAll(donaciones);
    }
}
