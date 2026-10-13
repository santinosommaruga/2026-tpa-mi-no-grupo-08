package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.InvalidPasswordException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Rol;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RolRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.UsuarioRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.LoginService;
import ar.edu.utn.frba.ddsi.donaciones.services.auth.GoogleAuthServiceImpl;
import ar.edu.utn.frba.ddsi.donaciones.utils.JwtUtil;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LoginServiceImpl implements LoginService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final GoogleAuthServiceImpl googleAuthService;

    public LoginServiceImpl(UsuarioRepository usuarioRepository,
                            RolRepository rolRepository,
                            JwtUtil jwtUtil,
                            GoogleAuthServiceImpl googleAuthService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.jwtUtil = jwtUtil;
        this.googleAuthService = googleAuthService;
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
    @Transactional
    public AuthResponse autenticarConGoogle(String idToken) throws Exception {
        // 1. Validar el idToken con Google
        GoogleIdToken.Payload payload = googleAuthService.verificarToken(idToken);
        String email = payload.getEmail();
        String nombre = (String) payload.get("name");

        // 2. Buscar si el usuario ya existe o crearlo si es su primer inicio de sesión
        Usuario usuario = usuarioRepository.findByNombreUsuario(email);

        if (usuario == null) {
            usuario = new Usuario();
            usuario.setNombre(nombre != null ? nombre : email);
            usuario.setNombreDeUsuario(email);
            // Generamos una contraseña aleatoria no adivinable para usuarios sociales
            usuario.setContrasenia(passwordEncoder.encode(UUID.randomUUID().toString()));

            // Asignar rol por defecto (ej. DONANTE o ADMIN)
            Rol rolPorDefecto = rolRepository.findByNombre("DONANTE");
            if (rolPorDefecto == null) {
                rolPorDefecto = rolRepository.findByID(1L);
            }
            usuario.setRol(rolPorDefecto);

            usuario = usuarioRepository.save(usuario);
        }

        // 3. Generar nuestros tokens JWT de la aplicación
        String accessToken = jwtUtil.generarAccessToken(usuario);
        String refreshToken = jwtUtil.generarRefreshToken(email);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public String generarAccessToken(Usuario usuario) {
        return jwtUtil.generarAccessToken(usuario);
    }

    @Override
    public String generarRefreshToken(String username) {
        return jwtUtil.generarRefreshToken(username);
    }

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
