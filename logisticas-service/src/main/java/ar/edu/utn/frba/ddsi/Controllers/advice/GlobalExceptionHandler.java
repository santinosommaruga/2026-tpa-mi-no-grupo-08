package ar.edu.utn.frba.ddsi.Controllers.advice;

import ar.edu.utn.frba.ddsi.DTOs.ErrorResponse;
import ar.edu.utn.frba.ddsi.Exceptions.CamionInexistenteException;
import ar.edu.utn.frba.ddsi.Exceptions.ErrorAPIException;
import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.Exceptions.ParadaInexistenteException;
import ar.edu.utn.frba.ddsi.Exceptions.RecursoDuplicadoException;
import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Exceptions.RutaInexistenteException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ResourceNotFoundException.class, CamionInexistenteException.class,
            RutaInexistenteException.class, ParadaInexistenteException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
        return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
    }

    @ExceptionHandler({EstadoInvalidoException.class, RecursoDuplicadoException.class})
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex) {
        return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {
        return build(HttpStatus.BAD_REQUEST, "bad_request", ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleBodyInvalido(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "bad_request", "El cuerpo de la request es inválido o está mal formado");
    }

    // Falla de un servicio externo (API de planificación, otros servicios del sistema)
    @ExceptionHandler(ErrorAPIException.class)
    public ResponseEntity<ErrorResponse> handleBadGateway(ErrorAPIException ex) {
        LOGGER.warn("Error en servicio externo: {}", ex.getMessage());
        return build(HttpStatus.BAD_GATEWAY, "bad_gateway", ex.getMessage());
    }

    // Mongo caído o inaccesible
    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ErrorResponse> handleBaseNoDisponible(DataAccessResourceFailureException ex) {
        LOGGER.error("No se pudo acceder a la base de datos", ex);
        return build(HttpStatus.SERVICE_UNAVAILABLE, "service_unavailable", "La base de datos no está disponible");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        // Las excepciones propias de Spring MVC (ruta inexistente, método no soportado, etc.)
        // ya traen su código HTTP; se respeta en vez de devolver 500.
        if (ex instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatus status = HttpStatus.valueOf(springError.getStatusCode().value());
            return build(status, status.name().toLowerCase(), ex.getMessage());
        }
        LOGGER.error("Error inesperado", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Ocurrió un error interno");
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(error, message, Instant.now()));
    }
}
