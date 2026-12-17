package ar.edu.utn.frba.ddsi.autenticacion.controllers;

import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.autenticacion.services.interfaces.LoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/cuenta")
public class CuentaController {

    private static final Logger log = LoggerFactory.getLogger(CuentaController.class);
    private static final int LARGO_MINIMO = 6;
    private final LoginService loginService;

    public CuentaController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PutMapping("/password")
    public ResponseEntity<?> cambiarPassword(@RequestBody Map<String, String> body, Authentication authentication) {
        String password = body.get("password");
        if (password == null || password.length() < LARGO_MINIMO) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "La contraseña debe tener al menos " + LARGO_MINIMO + " caracteres"));
        }
        String mail = authentication.getName();
        try {
            loginService.cambiarPassword(mail, password);
            log.info("Contraseña actualizada para {}", mail);
            return ResponseEntity.noContent().build();
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no encontrado"));
        }
    }
}