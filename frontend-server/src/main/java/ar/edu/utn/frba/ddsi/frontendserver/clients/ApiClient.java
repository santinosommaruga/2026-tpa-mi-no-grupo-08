package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Base de los clientes HTTP: si el servicio responde con error tira ApiException, si está caído ServicioNoDisponibleException
public abstract class ApiClient {
    // Los servicios mandan el error con un campo "message"
    private static final Pattern MENSAJE = Pattern.compile("\"message\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

    protected final RestClient http;
    private final String nombreServicio;

    protected ApiClient(String baseUrl, String nombreServicio) {
        this.http = RestClient.builder().baseUrl(baseUrl).build();
        this.nombreServicio = nombreServicio;
    }

    protected <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (RestClientResponseException e) {
            throw new ApiException(e.getStatusCode().value(), mensajeDe(e));
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException(nombreServicio);
        }
    }

    protected void ejecutar(Runnable llamada) {
        llamar(() -> {
            llamada.run();
            return null;
        });
    }

    private String mensajeDe(RestClientResponseException e) {
        Matcher m = MENSAJE.matcher(e.getResponseBodyAsString());
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"");
        }
        return "El servicio de " + nombreServicio + " respondió con un error (" + e.getStatusCode().value() + ")";
    }
}
