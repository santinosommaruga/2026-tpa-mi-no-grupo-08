package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;

public interface LoginService {
    Usuario autenticarUsuario(String username, String password);

    AuthResponse autenticarConGoogle(String idToken) throws Exception;

    String generarAccessToken(Usuario usuario);
    String generarRefreshToken(String username);
    String generarAccessTokenPorUsername(String username);

    UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username);
}
