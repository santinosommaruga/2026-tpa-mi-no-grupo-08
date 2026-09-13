package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.BienRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class BienRepositoryImplJPA implements BienRepository {
    private final BienRepositorySpringData springDataRepository;

    @Override
    public List<Bien> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public List<Bien> findByID(List<Long> idsBienes) {
        return springDataRepository.findByIdIn(idsBienes);
    }

    @Override
    public Bien findByID(Long idBien) {
        return springDataRepository.findById(idBien).orElse(null);
    }

    @Override
    public List<Bien> findBySubcategoria(Long idSubcategoria) {
        return springDataRepository.findBySubcategoriaId(idSubcategoria);
    }

    @Override
    public List<Bien> findByTipoBien(String tipoBien) {
        return springDataRepository.findByTipoBien(tipoBien);
    }

    @Override
    public Bien save(Bien entidad) {
        return springDataRepository.save(entidad);
    }

    @Override
    public void delete(Long idBien) {
        springDataRepository.deleteById(idBien);
    }
}
