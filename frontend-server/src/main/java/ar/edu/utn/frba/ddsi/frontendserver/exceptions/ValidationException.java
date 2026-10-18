package ar.edu.utn.frba.ddsi.frontendserver.exceptions;

import java.util.HashMap;
import java.util.Map;

// Errores de un formulario por campo, como en gestion-alumnos. El controller los pasa al BindingResult
public class ValidationException extends RuntimeException {
    private final Map<String, String> fieldErrors = new HashMap<>();

    public ValidationException(String message) {
        super(message);
    }

    public void addFieldError(String field, String error) {
        fieldErrors.put(field, error);
    }

    public boolean hasFieldErrors() {
        return !fieldErrors.isEmpty();
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
