/* package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("dev")
class DonanteConAutenticacionTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private Filter springSecurityFilterChain;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        // Se inyecta la cadena de filtros de Spring Security manualmente
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
    }

    private String obtenerAccessTokenAdmin() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin", "admin123");

        MvcResult result = mockMvc.perform(post("/api/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(responseBody, AuthResponse.class);
        return authResponse.getAccessToken();
    }

    @Test
    @DisplayName("POST /donantes con token de ADMIN debe crear el donante exitosamente (200 OK)")
    void crearDonante_ConTokenValidoAdmin_RetornaOk() throws Exception {
        String token = obtenerAccessTokenAdmin();

        DonanteRequest donanteRequest = new DonanteRequest(
                null,
                "HUMANO",
                "Juan Pérez",
                35123456L,
                null,
                null,
                LocalDate.of(1990, 5, 15),
                'M',
                "Av. Corrientes 1234",
                "MAIL",
                "1144445555",
                "juan.perez@email.com",
                "1144445555",
                List.of()
        );

        mockMvc.perform(post("/donantes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donanteRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreORazonSocial").value("Juan Pérez"))
                .andExpect(jsonPath("$.numeroDocumentoOCuil").value(35123456))
                .andExpect(jsonPath("$.mail").value("juan.perez@email.com"));
    }

    @Test
    @DisplayName("POST /donantes sin cabecera Authorization debe retornar 401 Unauthorized")
    void crearDonante_SinToken_RetornaUnauthorized() throws Exception {
        DonanteRequest donanteRequest = new DonanteRequest(
                null,
                "HUMANO",
                "Donante Anónimo",
                40111222L,
                null,
                null,
                LocalDate.of(1995, 1, 1),
                'M',
                "Sin Dirección",
                "MAIL",
                "1100000000",
                "anonimo@email.com",
                "1100000000",
                List.of()
        );

        mockMvc.perform(post("/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donanteRequest)))
                .andExpect(status().isUnauthorized());
    }
}
*/