package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.auth.GoogleLoginRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.auth.GoogleAuthServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.main.allow-bean-definition-overriding=true")
@ActiveProfiles("dev")
@Import(SocialLoginTest.FakeGoogleAuthTestConfig.class)
class SocialLoginTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private Filter springSecurityFilterChain;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    @TestConfiguration
    static class FakeGoogleAuthTestConfig {

        // Se declara el Bean extendiendo directamente GoogleAuthServiceImpl y cubriendo ambos nombres de Bean
        @Bean(name = {"googleAuthService", "googleAuthServiceImpl"})
        @Primary
        public GoogleAuthServiceImpl fakeGoogleAuthService() {
            return new GoogleAuthServiceImpl() {
                @Override
                public GoogleIdToken.Payload verificarToken(String idTokenString) throws Exception {
                    if ("valid-google-token".equals(idTokenString)) {
                        GoogleIdToken.Payload mockPayload = new GoogleIdToken.Payload();
                        mockPayload.setEmail("usuario.social@gmail.com");
                        mockPayload.set("name", "Usuario Social Google");
                        return mockPayload;
                    }
                    throw new IllegalArgumentException("Token de Google inválido");
                }
            };
        }
    }

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
    }

    @Test
    @DisplayName("POST /api/auth/google con token de Google válido debe registrar/loguear y retornar JWTs")
    void loginGoogle_ConTokenValido_RetornaOkYTokens() throws Exception {
        GoogleLoginRequest request = new GoogleLoginRequest("valid-google-token");

        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());
    }

    @Test
    @DisplayName("POST /api/auth/google con token inválido debe retornar 401 Unauthorized")
    void loginGoogle_ConTokenInvalido_RetornaUnauthorized() throws Exception {
        GoogleLoginRequest request = new GoogleLoginRequest("token-invalido");

        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
