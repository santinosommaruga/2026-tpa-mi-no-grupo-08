package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.frontendserver.dto.RefreshTokenDTO;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// El access token dura 15 minutos. Cuando un servicio responde 401, se pide uno nuevo a autenticación
// con el refresh token guardado en la sesión, así la persona no tiene que volver a iniciar sesión
@Component
public class RenovadorDeToken {
    private static final Logger LOGGER = LoggerFactory.getLogger(RenovadorDeToken.class);

    private final RestClient http;

    public RenovadorDeToken(@Value("${autenticacion.service.url:http://localhost:8082}") String authUrl) {
        this.http = RestClient.builder().baseUrl(authUrl).build();
    }

    // Devuelve true si consiguió un access token nuevo y lo guardó en la sesión
    public boolean renovar() {
        HttpSession sesion = sesionActual();
        if (sesion == null) return false;
        String refreshToken = (String) sesion.getAttribute("refreshToken");
        if (refreshToken == null) return false;
        try {
            AuthResponse respuesta = http.post().uri("/api/auth/refresh")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new RefreshTokenDTO(refreshToken))
                    .retrieve()
                    .body(AuthResponse.class);
            if (respuesta == null || respuesta.getAccessToken() == null) return false;
            sesion.setAttribute("accessToken", respuesta.getAccessToken());
            if (respuesta.getRefreshToken() != null) {
                sesion.setAttribute("refreshToken", respuesta.getRefreshToken());
            }
            LOGGER.info("Access token renovado");
            return true;
        } catch (Exception e) {
            LOGGER.warn("No se pudo renovar el access token: {}", e.getMessage());
            return false;
        }
    }

    private HttpSession sesionActual() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) return null;
        return attrs.getRequest().getSession(false);
    }
}
