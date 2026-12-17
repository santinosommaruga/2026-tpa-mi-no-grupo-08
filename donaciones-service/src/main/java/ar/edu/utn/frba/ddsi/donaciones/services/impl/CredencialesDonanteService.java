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

    // De la respuesta del registro solo nos interesa el token del link de bienvenida.
    // Los tokens de login del usuario no tienen por qué pasar por donaciones
    public static class AuthResponseDTO {
        private String tokenActivacion;

        public String getTokenActivacion() { return tokenActivacion; }
        public void setTokenActivacion(String tokenActivacion) { this.tokenActivacion = tokenActivacion; }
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
        String tokenActivacion = null;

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
                tokenActivacion = response.getTokenActivacion();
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

        // Link de bienvenida: token de un solo uso que vence a las 24 h (lo genera autenticación).
        // Si por algún motivo no vino, el mail lleva al login común y la clave temporal sigue sirviendo
        String link = (tokenActivacion != null && !tokenActivacion.isBlank())
                ? String.format("%s/activar?token=%s", urlFront, tokenActivacion)
                : String.format("%s/login", urlFront);

        notificacionPublisher.publicar(new NotificacionRequest(
                mail.get(),
                String.format("¡Hola, %s!%n%n"
                                + "Te damos la bienvenida a DonaTrack. Tu cuenta ya fue creada.%n%n"
                                + "Para definir tu contraseña e ingresar, hacé clic en este enlace (vence en 24 horas):%n"
                                + "%s%n%n"
                                + "Si el enlace venció, podés ingresar con estos datos y cambiar la contraseña después:%n"
                                + " - Usuario: %s%n"
                                + " - Contraseña temporal: %s",
                        nombre(donante), link, mail.get(), clave),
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
