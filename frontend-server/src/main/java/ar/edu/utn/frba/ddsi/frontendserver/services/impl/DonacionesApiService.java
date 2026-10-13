package ar.edu.utn.frba.ddsi.frontendserver.services.impl;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.frontendserver.dto.LoginRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class DonacionesApiService {

    private final WebClient webClient;
    private final String backendBaseUrl;

    public DonacionesApiService(@Value("${backend.service.url:http://localhost:8080}") String backendBaseUrl) {
        this.webClient = WebClient.builder().build();
        this.backendBaseUrl = backendBaseUrl;
    }

    /**
     * Autenticación tradicional por usuario y contraseña contra el backend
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
     * Autenticación Social Login (Google ID Token)
     */
    public AuthResponse loginGoogle(String idToken) {
        GoogleLoginRequest request = new GoogleLoginRequest(idToken);
        return webClient.post()
                .uri(backendBaseUrl + "/api/auth/google")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AuthResponse.class)
                .block();
    }
}
