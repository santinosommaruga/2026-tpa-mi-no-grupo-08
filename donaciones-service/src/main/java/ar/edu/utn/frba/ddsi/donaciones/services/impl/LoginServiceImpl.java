package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.UsuarioRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.LoginService;
import ar.edu.utn.frba.ddsi.donaciones.utils.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginServiceImpl implements LoginService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginServiceImpl(UsuarioRepository usuarioRepository, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public Usuario autenticarUsuario(String username, String password) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(username);

        if (usuario == null) {
            throw new ResourceNotFoundException("Usuario", username);
        }

        // Verificar la contraseña usando BCrypt
        if (!passwordEncoder.matches(password, usuario.getContrasenia())) {
            throw new InvalidPasswordException(username);
        }

        return usuario;
    }
    @Override
    public String generarAccessToken(Usuario usuario) {
        return jwtUtil.generarAccessToken(usuario);
    }
    @Override
    public String generarRefreshToken(String username) {
        return jwtUtil.generarRefreshToken(username);
    }

    /**
     * Regenera el access token a partir del username validado en un refresh token,
     * releyendo el usuario para que el rol y los permisos viajen siempre actualizados.
     */

    @Override
    public String generarAccessTokenPorUsername(String username) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(username);

        if (usuario == null) {
            throw new ResourceNotFoundException("Usuario", username);
        }

        return jwtUtil.generarAccessToken(usuario);
    }
    @Override
    public UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(username);

        if (usuario == null) {
            throw new ResourceNotFoundException("Usuario", username);
        }

        return UserRolesPermissionsDTO.builder()
                .username(usuario.getNombreDeUsuario())
                .rol(usuario.getRol())
                .permisos(usuario.getRol().getPermisos().stream().toList())
                .build();
    }

}