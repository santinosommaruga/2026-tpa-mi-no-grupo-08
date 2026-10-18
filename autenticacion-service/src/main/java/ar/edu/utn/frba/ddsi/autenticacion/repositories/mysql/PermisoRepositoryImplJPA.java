package ar.edu.utn.frba.ddsi.autenticacion.repositories.mysql;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.PermisoRepository;
import ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.spring.PermisoRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class PermisoRepositoryImplJPA implements PermisoRepository {

    private final PermisoRepositorySpringData springDataRepository;

    @Override
    public List<Permiso> findAll() {
        return springDataRepository.findAll();
    }

    @Override
    public Permiso findByID(Long idPermiso) {
        return springDataRepository.findById(idPermiso).orElse(null);
    }

    @Override
    public List<Permiso> findByID(List<Long> idsPermisos) {
        if(idsPermisos == null || idsPermisos.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsPermisos);
    }

    @Override
    public Permiso findByNombre(String nombrePermiso) {
        return springDataRepository.findByNombre(nombrePermiso).orElse(null);
    }

    @Override
    public Permiso save(Permiso permiso) {
        return springDataRepository.save(permiso);
    }

    @Override
    public List<Permiso> saveAll(List<Permiso> permisos) {
        return springDataRepository.saveAll(permisos);
    }

    @Override
    public void delete(Long idPermiso) {
        springDataRepository.deleteById(idPermiso);
    }
}