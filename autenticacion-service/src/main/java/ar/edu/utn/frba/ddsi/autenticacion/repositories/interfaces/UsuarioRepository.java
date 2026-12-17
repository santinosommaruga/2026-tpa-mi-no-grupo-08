package ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;

import java.util.List;

public interface UsuarioRepository {
  List<Usuario> findAll();
  Usuario findByID(Long idUsuario);
  List<Usuario> findByID(List<Long> idsUsuarios);
  Usuario findByMail(String mail);
  Usuario findByTokenActivacion(String hashToken);
  List<Usuario> findByRol(String nombreRol);
  Usuario save(Usuario usuario);
  List<Usuario> saveAll(List<Usuario> usuarios);
  void delete(Long idUsuario);
}
