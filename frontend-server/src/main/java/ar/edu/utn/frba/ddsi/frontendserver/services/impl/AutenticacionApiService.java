package ar.edu.utn.frba.ddsi.frontendserver.services.impl;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.frontendserver.dto.LoginRequest;
import ar.edu.utn.frba.ddsi.frontendserver.dto.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.HashMap;
import java.util.Map;

/**
 * Cliente HTTP del Frontend Server para comunicarse con autenticacion-service.
 * Incluye login tradicional, registro, autenticación con Google, consulta de roles/permisos
 * y cambio/seteo inicial de contraseña.
 */
@Service
public class AutenticacionApiService {

    private static final Logger log = LoggerFactory.getLogger(AutenticacionApiService.class);
    private final WebClient webClient;
    private final String backendBaseUrl;

    public AutenticacionApiService(@Value("${autenticacion.service.url:http://localhost:8082}") String backendBaseUrl) {
        this.webClient = WebClient.builder().build();
        this.backendBaseUrl = backendBaseUrl;
    }

    /**
     * Autenticación tradicional por usuario y contraseña (POST /api/auth)
     */
    public AuthResponse login(String username, String password) {
        try {
            LoginRequest request = new LoginRequest(username, password);
            return webClient.post()
                    .uri(backendBaseUrl + "/api/auth")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AuthResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error en login contra autenticacion-service: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Registro de nuevo usuario en la base de datos de autenticación (POST /api/auth/registrar)
     */
    public AuthResponse registrar(String username, String password, String rol, Long idDonante, Long idEntidadBeneficiaria) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("username", username);
            request.put("mail", username);
            request.put("password", password != null ? password : "");
            request.put("rol", rol);
            if (idDonante != null) request.put("idDonante", idDonante);
            if (idEntidadBeneficiaria != null) request.put("idEntidadBeneficiaria", idEntidadBeneficiaria);

            return webClient.post()
                    .uri(backendBaseUrl + "/api/auth/registrar")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AuthResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error al registrar usuario en autenticacion-service: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Autenticación y Registro Social con Google (POST /api/auth/google).
     * Proporciona tanto loginGoogle como loginConGoogle para compatibilidad total con GoogleAuthController.
     */
    public AuthResponse loginGoogle(String idToken, String perfil) {
        return loginConGoogle(idToken, perfil);
    }

    public AuthResponse loginConGoogle(String idToken, String perfil) {
        try {
            GoogleLoginRequest request = new GoogleLoginRequest(idToken, perfil);
            return webClient.post()
                .uri(backendBaseUrl + "/api/auth/google")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AuthResponse.class)
                .block();
        } catch (WebClientResponseException.NotFound e) {
            throw new ApiException(404, "Usuario no registrado");
        } catch (Exception e) {
            log.error("Error al autenticar con Google en autenticacion-service: {}", e.getMessage());
            throw new ServicioNoDisponibleException("No se pudo conectar con el servicio de autenticación para Google Login");
        }
    }

    /**
     * Consulta de roles y permisos de un usuario autenticado (GET /api/auth/user/roles-permisos)
     * Soporta tanto obtenerRolesYPermisos como obtenerRolesYPermisosUsuario.
     */
    public UserRolesPermissionsDTO obtenerRolesYPermisos(String token) {
        return obtenerRolesYPermisosUsuario(token);
    }

    public UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String token) {
        try {
            return webClient.get()
                    .uri(backendBaseUrl + "/api/auth/user/roles-permisos")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .bodyToMono(UserRolesPermissionsDTO.class)
                    .block();
        } catch (Exception e) {
            log.error("Error al obtener roles y permisos en autenticacion-service: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Cambio de contraseña del usuario logueado (PUT /api/cuenta/password).
     * Autenticación toma el usuario del token, no de un mail que mandemos.
     */
    public boolean cambiarPassword(String accessToken, String nuevaPassword) {
        try {
            webClient.put()
                    .uri(backendBaseUrl + "/api/cuenta/password")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("password", nuevaPassword))
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            return true;
        } catch (Exception e) {
            log.error("No se pudo actualizar la contraseña: {}", e.getMessage());
            return false;
        }
    }
    /**
     * Define la contraseña con el token del mail de bienvenida (POST /api/auth/activar).
     * Devuelve los tokens de login, o null si el link venció o ya se usó.
     */
    public AuthResponse activarCuenta(String tokenActivacion, String nuevaPassword) {
        try {
            return webClient.post()
                    .uri(backendBaseUrl + "/api/auth/activar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("token", tokenActivacion, "password", nuevaPassword))
                    .retrieve()
                    .bodyToMono(AuthResponse.class)
                    .block();
        } catch (Exception e) {
            log.warn("No se pudo activar la cuenta: {}", e.getMessage());
            return null;
        }
    }
}
