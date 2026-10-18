package ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermisoRepositorySpringData extends JpaRepository<Permiso, Long> {

    Optional<Permiso> findByNombre(String nombre);
    List<Permiso> findByIdIn(List<Long> ids);
}