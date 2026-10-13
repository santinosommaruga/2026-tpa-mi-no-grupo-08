package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Rol;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RolRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.RolRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class RolRepositoryImplJPA implements RolRepository {

    private final RolRepositorySpringData springDataRepository;
    @Override
    public List<Rol> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Rol findByID(Long idRol) {
        return springDataRepository.findById(idRol).orElse(null);
    }

    @Override
    public List<Rol> findByID(List<Long> idsRoles) {
        if(idsRoles == null || idsRoles.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsRoles);
    }

    @Override
    public Rol findByNombre(String nombreRol) {
        return springDataRepository.findByNombre(nombreRol).orElse(null);
    }

    @Override
    public Rol save(Rol rol) {
        return springDataRepository.save(rol);
    }

    @Override
    public List<Rol> saveAll(List<Rol> roles) {
        return springDataRepository.saveAll(roles);
    }

    @Override
    public void delete(Long idRol) {
        springDataRepository.deleteById(idRol);
    }
}
