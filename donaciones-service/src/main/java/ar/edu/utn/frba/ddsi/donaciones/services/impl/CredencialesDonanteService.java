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

// Flujo 1, puntos 3 y 4: a cada donante nuevo de la carga masiva se le crea su usuario en autenticación
// (rol DONANTE) y se le manda un mail de bienvenida con las credenciales. Si falla, la importación sigue:
// el donante queda cargado y se puede crear el usuario a mano.
@Service
public class CredencialesDonanteService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CredencialesDonanteService.class);
    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LARGO_CLAVE = 10;

    private final RestClient autenticacion;
    private final NotificacionPublisher notificacionPublisher;
    private final String urlFront;
    private final SecureRandom random = new SecureRandom();

    public CredencialesDonanteService(@Value("${autenticacion.service.url:http://localhost:8082}") String urlAutenticacion,
                                      @Value("${donatrack.front.url:http://localhost:8081}") String urlFront,
                                      NotificacionPublisher notificacionPublisher) {
        this.autenticacion = RestClient.builder().baseUrl(urlAutenticacion).build();
        this.urlFront = urlFront;
        this.notificacionPublisher = notificacionPublisher;
    }

    // Devuelve true si se creó el usuario y se publicó el mail
    public boolean crearUsuarioYEnviarCredenciales(Donante donante) {
        Optional<String> mail = mailDe(donante);
        if (donante.getId() == null || mail.isEmpty()) {
            LOGGER.info("Donante {} sin mail: no se le crea usuario", donante.getId());
            return false;
        }
        String clave = generarClave();
        try {
            autenticacion.post().uri("/api/auth/registrar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "mail", mail.get(),
                            "password", clave,
                            "nombre", nombre(donante),
                            "rol", "DONANTE",
                            "idDonante", donante.getId(),
                            // Si el mail ya tiene usuario (otro donante, una entidad o un admin) no se lo toca
                            "soloSiNoExiste", true))
                    .retrieve()
                    .toBodilessEntity();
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

        notificacionPublisher.publicar(new NotificacionRequest(
                mail.get(),
                // El saludo va acá porque donaciones conoce el nombre; notificaciones solo conoce el mail
                String.format("¡Hola, %s!%n%n"
                        + "Te damos la bienvenida a DonaTrack. Ya podés seguir tus donaciones ingresando en:%n"
                        + "%s/login%n%n"
                        + "Usuario: %s%n"
                        + "Contraseña temporal: %s%n%n"
                        + "Te recomendamos cambiarla después de ingresar.",
                        nombre(donante), urlFront, mail.get(), clave),
                MedioNotificacion.EMAIL,
                // GENERICO y no BIENVENIDA: la plantilla de BIENVENIDA en notificaciones no incluye {mensaje} y se perderían las credenciales
                TipoNotificacion.GENERICO));
        LOGGER.info("Usuario creado para el donante {} y credenciales enviadas a {}", donante.getId(), mail.get());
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
