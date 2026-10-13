package ar.edu.utn.frba.ddsi.frontendserver.services.impl;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.RefreshTokenDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

/**
 * Cliente HTTP genérico para el Frontend Server.
 * Si el usuario está autenticado, inyecta automáticamente el Access Token de la sesión
 * en el header Authorization Bearer y gestiona el refresh automático de tokens en caso de 401.
 * Si el usuario NO está autenticado (ej. visitante anónimo en la Landing Page pública),
 * ejecuta la petición GET pública sin header Authorization de forma segura sin lanzar excepción.
 */
@Service
public class WebApiCallerServiceImpl implements WebApiCallerService {

    private static final Logger log = LoggerFactory.getLogger(WebApiCallerServiceImpl.class);

    private final WebClient webClient;
    private final String backendBaseUrl;

    public WebApiCallerServiceImpl(@Value("${backend.service.url:http://localhost:8080}") String backendBaseUrl) {
        this.webClient = WebClient.builder().build();
        this.backendBaseUrl = backendBaseUrl;
    }

    @FunctionalInterface
    public interface ApiCall<T> {
        T execute(String accessToken) throws Exception;
    }

    public <T> T executeWithTokenRetry(ApiCall<T> apiCall) {
        String accessToken = getAccessTokenFromSession();
        String refreshToken = getRefreshTokenFromSession();

        if (accessToken == null) {
            throw new RuntimeException("Usuario no autenticado en la sesión actual");
        }

        try {
            // Intento 1: llamada con el Access Token actual
            return apiCall.execute(accessToken);
        } catch (WebClientResponseException e) {
            if ((e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.FORBIDDEN) && refreshToken != null) {
                try {
                    // Intento de refrescar el token
                    AuthResponse newTokens = refreshToken(refreshToken);

                    // Intento 2: reintenta la llamada con el nuevo Access Token
                    return apiCall.execute(newTokens.getAccessToken());
                } catch (Exception refreshError) {
                    throw new RuntimeException("Sesión expirada. Por favor vuelva a iniciar sesión.", refreshError);
                }
            }
            throw new RuntimeException("Error en llamada al backend: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de comunicación con el backend: " + e.getMessage(), e);
        }
    }

    public <T> T get(String path, Class<T> responseType) {
        String accessToken = getAccessTokenFromSession();
        if (accessToken != null) {
            // Usuario autenticado: ejecuta con Bearer Token y reintento automático
            return executeWithTokenRetry(token ->
                    webClient.get()
                            .uri(backendBaseUrl + path)
                            .header("Authorization", "Bearer " + token)
                            .retrieve()
                            .bodyToMono(responseType)
                            .block()
            );
        } else {
            // Visitante público sin sesión activa (ej: métricas de la landing page)
            try {
                return webClient.get()
                        .uri(backendBaseUrl + path)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block();
            } catch (Exception e) {
                log.warn("Error en llamada GET pública a {}{}: {}", backendBaseUrl, path, e.getMessage());
                return null;
            }
        }
    }

    public <T> List<T> getList(String path, Class<T> responseType) {
        String accessToken = getAccessTokenFromSession();
        if (accessToken != null) {
            return executeWithTokenRetry(token ->
                    webClient.get()
                            .uri(backendBaseUrl + path)
                            .header("Authorization", "Bearer " + token)
                            .retrieve()
                            .bodyToFlux(responseType)
                            .collectList()
                            .block()
            );
        } else {
            try {
                return webClient.get()
                        .uri(backendBaseUrl + path)
                        .retrieve()
                        .bodyToFlux(responseType)
                        .collectList()
                        .block();
            } catch (Exception e) {
                log.warn("Error en llamada GET List pública a {}{}: {}", backendBaseUrl, path, e.getMessage());
                return List.of();
            }
        }
    }

    public <T> T post(String path, Object body, Class<T> responseType) {
        return executeWithTokenRetry(token ->
                webClient.post()
                        .uri(backendBaseUrl + path)
                        .header("Authorization", "Bearer " + token)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public <T> T put(String path, Object body, Class<T> responseType) {
        return executeWithTokenRetry(token ->
                webClient.put()
                        .uri(backendBaseUrl + path)
                        .header("Authorization", "Bearer " + token)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public void delete(String path) {
        executeWithTokenRetry(token -> {
            webClient.delete()
                    .uri(backendBaseUrl + path)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            return null;
        });
    }

    private AuthResponse refreshToken(String refreshToken) {
        RefreshTokenDTO refreshRequest = new RefreshTokenDTO(refreshToken);
        AuthResponse response = webClient.post()
                .uri(backendBaseUrl + "/api/auth/refresh")
                .bodyValue(refreshRequest)
                .retrieve()
                .bodyToMono(AuthResponse.class)
                .block();

        if (response != null && response.getAccessToken() != null) {
            updateTokensInSession(response.getAccessToken(), response.getRefreshToken());
        }
        return response;
    }

    private String getAccessTokenFromSession() {
        HttpServletRequest request = getCurrentHttpRequest();
        return request != null ? (String) request.getSession().getAttribute("accessToken") : null;
    }

    private String getRefreshTokenFromSession() {
        HttpServletRequest request = getCurrentHttpRequest();
        return request != null ? (String) request.getSession().getAttribute("refreshToken") : null;
    }

    private void updateTokensInSession(String accessToken, String refreshToken) {
        HttpServletRequest request = getCurrentHttpRequest();
        if (request != null) {
            request.getSession().setAttribute("accessToken", accessToken);
            if (refreshToken != null) {
                request.getSession().setAttribute("refreshToken", refreshToken);
            }
        }
    }

    private HttpServletRequest getCurrentHttpRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}
