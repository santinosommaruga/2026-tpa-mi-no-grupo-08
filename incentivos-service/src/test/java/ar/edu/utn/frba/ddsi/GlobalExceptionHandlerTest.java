package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.controllers.advice.GlobalExceptionHandler;
import ar.edu.utn.frba.ddsi.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @RestController
    static class ControllerDePrueba {
        @GetMapping("/no-encontrado")
        void noEncontrado() { throw new ResourceNotFoundException("No se encontró el donante 1"); }

        @GetMapping("/conflicto")
        void conflicto() { throw new ConflictException("El donante 1 no tiene categoria activa"); }

        @GetMapping("/argumento-invalido")
        void argumentoInvalido() { throw new IllegalArgumentException("La cantidad de meses necesarios debe ser mayor que 0"); }

        @GetMapping("/integridad")
        void integridad() { throw new DataIntegrityViolationException("Duplicate entry"); }

        @GetMapping("/mysql-caido")
        void mysqlCaido() { throw new CannotCreateTransactionException("Could not open JPA EntityManager"); }

        @GetMapping("/inesperado")
        void inesperado() { throw new NullPointerException("bug"); }

        @GetMapping("/ranking/{mes}")
        void ranking(@PathVariable YearMonth mes) { }

        @PostMapping("/body")
        void body(@RequestBody Dato dato) { }

        record Dato(String valor) { }
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ControllerDePrueba())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void recursoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/no-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("not_found"))
                .andExpect(jsonPath("$.message").value("No se encontró el donante 1"));
    }

    @Test
    void estadoDelDonanteInconsistenteDevuelve409() throws Exception {
        mockMvc.perform(get("/conflicto")).andExpect(status().isConflict());
    }

    @Test
    void argumentoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/argumento-invalido")).andExpect(status().isBadRequest());
    }

    @Test
    void violacionDeIntegridadDevuelve409() throws Exception {
        mockMvc.perform(get("/integridad")).andExpect(status().isConflict());
    }

    @Test
    void baseCaidaDevuelve503() throws Exception {
        mockMvc.perform(get("/mysql-caido")).andExpect(status().isServiceUnavailable());
    }

    @Test
    void mesConFormatoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/ranking/septiembre")).andExpect(status().isBadRequest());
    }

    @Test
    void bodyMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_JSON).content("{ no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void metodoNoSoportadoRespetaEl405DeSpring() throws Exception {
        mockMvc.perform(post("/no-encontrado")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void errorInesperadoDevuelve500SinExponerDetalles() throws Exception {
        mockMvc.perform(get("/inesperado"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Ocurrió un error interno"));
    }
}
