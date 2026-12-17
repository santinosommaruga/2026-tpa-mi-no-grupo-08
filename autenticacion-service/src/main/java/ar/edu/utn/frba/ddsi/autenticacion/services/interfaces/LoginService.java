package ar.edu.utn.frba.ddsi.autenticacion.services.interfaces;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RegisterRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuarios.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;

public interface LoginService {
  Usuario autenticarUsuario(String username, String password);
  AuthResponse autenticarConGoogle(String idToken, String perfil) throws Exception;
  AuthResponse registrarUsuario(RegisterRequest registerRequest);
  String generarAccessToken(Usuario usuario);
  String generarRefreshToken(String username);
  String generarAccessTokenPorUsername(String username);
  UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username);
  boolean cambiarPassword(String mail, String nuevaPassword);
  AuthResponse activarCuenta(String token, String nuevaPassword);
}
