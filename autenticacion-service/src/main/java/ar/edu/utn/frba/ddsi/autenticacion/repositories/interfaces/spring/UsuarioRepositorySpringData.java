package ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.spring;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepositorySpringData extends JpaRepository<Usuario, Long> {
  Optional<Usuario> findByMail(String mail);
  Optional<Usuario> findByTokenActivacion(String tokenActivacion);
  List<Usuario> findByRol_Nombre(String nombre);
  List<Usuario> findByIdIn(List<Long> ids);
}
