package ar.edu.utn.frba.ddsi.frontendserver.services.impl;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.frontendserver.dto.LoginRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class AutenticacionApiService {

    private static final Logger log = LoggerFactory.getLogger(AutenticacionApiService.class);
    private final WebClient webClient;
    private final String backendBaseUrl;

    public AutenticacionApiService(@Value("${autenticacion.service.url:http://localhost:8080}") String backendBaseUrl) {
        this.webClient = WebClient.builder().build();
        this.backendBaseUrl = backendBaseUrl;
    }

    /**
     * Autenticación tradicional por usuario y contraseña contra el servicio de autenticación
     */
    public AuthResponse login(String username, String password) {
        LoginRequest request = new LoginRequest(username, password);
        return webClient.post()
                .uri(backendBaseUrl + "/api/auth")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AuthResponse.class)
                .block();
    }

    /**
     * Registro de nuevo usuario en la base de datos de autenticación (donatrack_auth -> tabla usuario)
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
                    .uri(backendBaseUrl + "/api/auth/register")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AuthResponse.class)
                    .block();
        } catch (Exception e) {
            log.info("Aviso: El servicio de autenticación no requiere/expone registro REST directo (/api/auth/register). Se continúa con sesión web local.");
            return null;
        }
    }

    /**
     * Autenticación y Registro Social con Google (Google ID Token + Perfil Opcional)
     */
    public AuthResponse loginGoogle(String idToken, String perfil) {
        GoogleLoginRequest request = new GoogleLoginRequest(idToken, perfil);
        return webClient.post()
                .uri(backendBaseUrl + "/api/auth/google")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AuthResponse.class)
                .block();
    }
}
