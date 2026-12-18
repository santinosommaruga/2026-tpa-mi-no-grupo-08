package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Da de alta al donante en el programa de incentivos (categoría inicial y su primera misión).
 * Si incentivos no responde, el alta del donante sigue igual: solo se registra en el log.
 */
@Service
public class AltaIncentivosService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AltaIncentivosService.class);

    private final RestClient incentivos;

    public AltaIncentivosService(@Value("${incentivos.service.url:http://localhost:8084}") String urlIncentivos) {
        this.incentivos = RestClient.builder().baseUrl(urlIncentivos).build();
    }

    public void darDeAlta(Donante donante) {
        if (donante == null || donante.getId() == null) return;

        Optional<Contacto> contacto = contactoPreferido(donante.getContactos());
        // HashMap y no Map.of: el contacto puede venir vacío
        Map<String, Object> alta = new HashMap<>();
        alta.put("id", donante.getId());
        alta.put("nombreUsuario", donante.getNombreORazonSocial());
        alta.put("contacto", contacto.map(Contacto::getContacto).orElse(null));
        alta.put("medioNotificacion", contacto.map(c -> medio(c)).orElse(null));

        try {
            incentivos.post().uri("/incentivos-service/donantes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(alta)
                    .retrieve()
                    .toBodilessEntity();
            LOGGER.info("Donante {} dado de alta en incentivos", donante.getId());
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
                // Ya estaba registrado (por ejemplo, alta del admin que pasa dos veces por acá): no es un error
                LOGGER.debug("El donante {} ya estaba en incentivos", donante.getId());
            } else {
                LOGGER.warn("Incentivos rechazó el alta del donante {}: {}", donante.getId(), e.getMessage());
            }
        } catch (RestClientException e) {
            LOGGER.warn("Incentivos no disponible: el donante {} no quedó dado de alta ({})", donante.getId(), e.getMessage());
        }
    }

    // El preferido; si no hay ninguno marcado, el primero
    private Optional<Contacto> contactoPreferido(List<Contacto> contactos) {
        if (contactos == null) return Optional.empty();
        return contactos.stream().filter(Objects::nonNull).filter(Contacto::isPreferido).findFirst()
                .or(() -> contactos.stream().filter(Objects::nonNull).findFirst());
    }

    // Los medios de incentivos: EMAIL, SMS o WHATSAPP
    private String medio(Contacto contacto) {
        return switch (contacto.getTipoContactoEnum()) {
            case MAIL -> "EMAIL";
            case WHATSAPP -> "WHATSAPP";
            case TELEFONO -> "SMS";
        };
    }
}
