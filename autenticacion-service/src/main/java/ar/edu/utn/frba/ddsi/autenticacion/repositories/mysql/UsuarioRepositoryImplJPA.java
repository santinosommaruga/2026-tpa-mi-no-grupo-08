package ar.edu.utn.frba.ddsi.autenticacion.repositories.mysql;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.spring.UsuarioRepositorySpringData;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"dev", "default"})
@AllArgsConstructor
public class UsuarioRepositoryImplJPA implements UsuarioRepository {

  private final UsuarioRepositorySpringData springDataRepository;

  @Override
  public List<Usuario> findAll() {
    return springDataRepository.findAll();
  }

  @Override
  public Usuario findByID(Long idUsuario) {
    return springDataRepository.findById(idUsuario).orElse(null);
  }

  @Override
  public List<Usuario> findByID(List<Long> idsUsuarios) {
    if (idsUsuarios == null || idsUsuarios.isEmpty()) return List.of();
    return springDataRepository.findByIdIn(idsUsuarios);
  }

  @Override
  public Usuario findByMail(String mail) {
    return springDataRepository.findByMail(mail).orElse(null);
  }

  @Override
  public Usuario findByTokenActivacion(String hashToken) {
    return springDataRepository.findByTokenActivacion(hashToken).orElse(null);
  }

  @Override
  public List<Usuario> findByRol(String nombreRol) {
    return springDataRepository.findByRol_Nombre(nombreRol);
  }

  @Override
  public Usuario save(Usuario usuario) {
    return springDataRepository.save(usuario);
  }

  @Override
  public List<Usuario> saveAll(List<Usuario> usuarios) {
    return springDataRepository.saveAll(usuarios);
  }

  @Override
  public void delete(Long idUsuario) {
    springDataRepository.deleteById(idUsuario);
  }
}
