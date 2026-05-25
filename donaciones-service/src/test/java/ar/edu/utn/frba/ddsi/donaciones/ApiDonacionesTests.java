package ar.edu.utn.frba.ddsi.donaciones;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class ApiDonacionesTests {
    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;
    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }
    @Test
    void altaDonanteHumano_ok() throws Exception {
        String requestBody = """
            {
                "id": 1,
                "nombre": "El Diego",
                "fechaDeNacimiento": "1960-10-30",
                "numeroDocumento": 1010101010,
                "genero": "M",
                "direccion": "Segurola y La Habana 4310 7mo piso",
                "tipoContactoPreferido": "MAIL",
                "telefono": "1010101010",
                "mail": "eldiego@goldelsiglo.com",
                "whatsapp": "1010101010"
            }
            """;
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/crear/humano")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String donanteHumanoBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteHumanoBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"));
    }
}
