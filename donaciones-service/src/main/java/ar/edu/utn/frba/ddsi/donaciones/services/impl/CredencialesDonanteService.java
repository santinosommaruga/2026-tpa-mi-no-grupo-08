package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.MedioNotificacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.TipoNotificacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.security.SecureRandom;
import java.util.Map;
import java.util.Optional;

@Service
public class CredencialesDonanteService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CredencialesDonanteService.class);
    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LARGO_CLAVE = 10;

    private final RestClient autenticacion;
    private final NotificacionPublisher notificacionPublisher;
    private final String urlFront;
    private final SecureRandom random = new SecureRandom();

    public static class AuthResponseDTO {
        private String accessToken;
        private String refreshToken;
        private String nombre;

        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
    }

    public CredencialesDonanteService(@Value("${autenticacion.service.url:http://localhost:8082}") String urlAutenticacion,
                                      @Value("${donatrack.front.url:http://localhost:8081}") String urlFront,
                                      NotificacionPublisher notificacionPublisher) {
        this.autenticacion = RestClient.builder().baseUrl(urlAutenticacion).build();
        this.urlFront = urlFront;
        this.notificacionPublisher = notificacionPublisher;
    }

    public boolean crearUsuarioYEnviarCredenciales(Donante donante) {
        Optional<String> mail = mailDe(donante);
        if (donante.getId() == null || mail.isEmpty()) {
            LOGGER.info("Donante {} sin mail: no se le crea usuario", donante.getId());
            return false;
        }
        String clave = generarClave();
        String tokenAcceso = null;

        try {
            AuthResponseDTO response = autenticacion.post().uri("/api/auth/registrar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "mail", mail.get(),
                            "password", clave,
                            "nombre", nombre(donante),
                            "rol", "DONANTE",
                            "idDonante", donante.getId(),
                            "soloSiNoExiste", true))
                    .retrieve()
                    .body(AuthResponseDTO.class);
            if (response != null) {
                tokenAcceso = response.getAccessToken();
            }
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 409) {
                LOGGER.info("El mail {} del donante {} ya tiene usuario: no se crea otro ni se mandan credenciales",
                        mail.get(), donante.getId());
                return false;
            }
            LOGGER.warn("No se creó el usuario del donante {} ({}): autenticación respondió {}",
                    donante.getId(), mail.get(), e.getStatusCode().value());
            return false;
        } catch (Exception e) {
            LOGGER.warn("No se creó el usuario del donante {}: autenticación no disponible ({})", donante.getId(), e.getMessage());
            return false;
        }

        // Enlace autogenerado con token JWT que autologuea al usuario y lo redirige al flujo de seteo de contraseña
        String linkAutoLogin = (tokenAcceso != null && !tokenAcceso.isBlank())
                ? String.format("%s/login/token?token=%s", urlFront, tokenAcceso)
                : String.format("%s/login", urlFront);

        notificacionPublisher.publicar(new NotificacionRequest(
                mail.get(),
                String.format("¡Hola, %s!%n%n"
                                + "Te damos la bienvenida a DonaTrack. Tu cuenta ha sido creada exitosamente.%n%n"
                                + "Para ingresar automáticamente y definir tu contraseña personal, hacé clic en el siguiente enlace:%n"
                                + "%s%n%n"
                                + "Datos de acceso alternativos:%n"
                                + " - Usuario: %s%n"
                                + " - Contraseña temporal: %s",
                        nombre(donante), linkAutoLogin, mail.get(), clave),
                MedioNotificacion.EMAIL,
                TipoNotificacion.GENERICO));
        LOGGER.info("Usuario creado para el donante {} y correo enviado a {}", donante.getId(), mail.get());
        return true;
    }

    private Optional<String> mailDe(Donante donante) {
        if (donante.getContactos() == null) return Optional.empty();
        return donante.getContactos().stream()
                .filter(c -> c != null && c.getTipoContactoEnum() == TipoContactoEnum.MAIL)
                .map(Contacto::getContacto)
                .filter(m -> m != null && m.contains("@"))
                .map(String::trim)
                .findFirst();
    }

    private String nombre(Donante donante) {
        String nombre = donante.getNombreORazonSocial();
        return nombre == null || nombre.isBlank() ? "donante" : nombre.trim();
    }

    private String generarClave() {
        StringBuilder clave = new StringBuilder(LARGO_CLAVE);
        for (int i = 0; i < LARGO_CLAVE; i++) {
            clave.append(CARACTERES.charAt(random.nextInt(CARACTERES.length())));
        }
        return clave.toString();
    }
}
