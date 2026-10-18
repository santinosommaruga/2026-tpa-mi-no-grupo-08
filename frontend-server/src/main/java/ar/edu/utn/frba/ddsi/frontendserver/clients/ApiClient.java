package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class ApiClient {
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

    protected String tokenDeSesion() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            var session = attrs.getRequest().getSession(false);
            return session != null ? (String) session.getAttribute("accessToken") : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String mensajeDe(RestClientResponseException e) {
        Matcher m = MENSAJE.matcher(e.getResponseBodyAsString());
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"");
        }
        return "El servicio de " + nombreServicio + " respondió con un error (" + e.getStatusCode().value() + ")";
    }
}