package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;

import java.util.List;

public interface UsuarioRepository {
    List<Usuario> findAll();
    Usuario findByID(Long idUsuario);
    List<Usuario> findByID(List<Long> idsUsuarios);
    Usuario findByNombreUsuario(String nombreUsuario);
    Usuario save(Usuario usuario);
    List<Usuario> saveAll(List<Usuario> usuarios);
    void delete(Long idUsuario);
}