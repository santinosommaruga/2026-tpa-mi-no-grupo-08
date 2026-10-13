package ar.edu.utn.frba.ddsi.donaciones.repositories.mysql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.UsuarioRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.UsuarioRepositorySpringData;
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
        if(idsUsuarios == null || idsUsuarios.isEmpty()) return List.of();
        return springDataRepository.findByIdIn(idsUsuarios);
    }

    @Override
    public Usuario findByNombreUsuario(String nombreUsuario) {
        return springDataRepository.findByNombreDeUsuario(nombreUsuario).orElse(null);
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
