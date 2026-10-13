package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Usuario;

public interface LoginService {

    public Usuario autenticarUsuario(String username, String password);
    public String generarAccessToken(Usuario usuario);
    public String generarRefreshToken(String username);
    /**
     * Regenera el access token a partir del username validado en un refresh token,
     * releyendo el usuario para que el rol y los permisos viajen siempre actualizados.
     */
    public String generarAccessTokenPorUsername(String username);
    public UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username);
}