package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolRepositorySpringData extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(String nombre);
    List<Rol> findByIdIn(List<Long> ids);
}