package ar.edu.utn.frba.ddsi.frontendserver.exceptions;

import java.util.HashMap;
import java.util.Map;

// Errores de validación de un formulario, por campo (mismo esquema que gestion-alumnos-front-server).
// El controller los pasa al BindingResult para que la vista los muestre con th:errors.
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
