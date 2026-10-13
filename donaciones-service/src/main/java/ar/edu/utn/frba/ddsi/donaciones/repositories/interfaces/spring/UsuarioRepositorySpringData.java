package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepositorySpringData extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreDeUsuario(String nombreDeUsuario);
    List<Usuario> findByIdIn(List<Long> ids);

}