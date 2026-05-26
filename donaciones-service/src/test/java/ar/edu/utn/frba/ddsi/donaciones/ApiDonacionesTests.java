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

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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

    private String requestBodyHumano1_completo = """
            {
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
    // Al menos el nombre, el numero de documento y el tipo de contacto preferido coincidiendo con el contacto
    private String requestBodyHumano1_obligatorio = """
            {
                "nombre": "El Diego",
                "numeroDocumento": 1010101010,
                "tipoContactoPreferido": "MAIL",
                "mail": "eldiego@goldelsiglo.com"
            }
            """;
    private String requestBodyHumano1_conNulos = """
        {
            "nombre": "El Diego",
            "fechaDeNacimiento": null,
            "numeroDocumento": 1010101010,
            "genero": null,
            "direccion": null,
            "tipoContactoPreferido": "MAIL",
            "telefono": null,
            "mail": "eldiego@goldelsiglo.com",
            "whatsapp": null
        }
        """;
    private String requestBodyHumano2_completo = """
            {
                "nombre": "Lionel Scaloni",
                "fechaDeNacimiento": "1978-05-16",
                "numeroDocumento": 543625212,
                "genero": "M",
                "direccion": "Pujato",
                "tipoContactoPreferido": "MAIL",
                "telefono": "543625212",
                "mail": "lioscaloni@scaloneta.com",
                "whatsapp": "543625212"
            }
            """;


    /*
     * -----------------------
     * ------> DONANTE <------
     * --->CASOS FELICES<-----
     * -----------------------
     */
    @Test
    void altaDonanteHumano_TodosLosCampos_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBodyHumano1_completo))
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
                .andDo(print())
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
    @Test
    void altaDonanteHumano_CamposObligatorios_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andReturn();
        String donanteHumanoBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteHumanoBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"));
    }
    @Test
    void updateDonanteHumano_TodosLosCampos_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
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
        MvcResult updateDonanteHumano = mockMvc.perform(put("/donantes/humano/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano2_completo))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();
    }
    @Test
    void updateDonanteHumano_ObligatorioATodos_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andReturn();
        String donanteHumanoBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteHumanoBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        MvcResult updateDonanteHumano = mockMvc.perform(put("/donantes/humano/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano2_completo))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();
    }
    @Test
    void updateDonanteHumano_TodosAObligatorio_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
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
        MvcResult updateDonanteHumano = mockMvc.perform(put("/donantes/humano/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_conNulos))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value(nullValue()))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value(nullValue()))
                .andExpect(jsonPath("$.direccion").value(nullValue()))
                .andExpect(jsonPath("$.telefono").value(nullValue()))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value(nullValue()))
                .andReturn();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"));
    }
    @Test
    void deleteDonanteHumano_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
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
        mockMvc.perform(delete("/donantes/{idDonante}", donanteID))
                .andDo(print())
                .andExpect(status().isNoContent());
    }

    /*
    * -----------------------
    * ------> DONANTE <------
    * -->CASOS NO FELICES<---
    * -----------------------
    */

    @Test
    void altaRepresentante_ok() throws Exception {
        String requestBody = """
            {
                "id": 1,
                "nombre": "Leo Messi",
                "tipoContactoPreferido": "MAIL",
                "telefono": "1010101010",
                "mail": "leito@8balonesdeoro.com",
                "whatsapp": "1010101010"
            }
            """;
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String representanteBody = altaRepresentante.getResponse().getContentAsString();
        Number representanteIDNumero = JsonPath.read(representanteBody, "$.id");
        long representanteID = representanteIDNumero.longValue();

        /*mockMvc.perform(get("/donantes/{idDonante}", representanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"));*/
    }
    void altaDonanteJuridico_ok() throws Exception {
        String requestBody = """
            {
                "id": 1,
                "nombre": "Blanquiceleste S.A.",
                "fechaDeNacimiento": "1903-03-25",
                "tipoJuridico": "EMPRESA",
                "rubro": "Futbol",
                "direccion": "Avenida Mitre 934",
                "tipoContactoPreferido": "MAIL",
                "telefono": "00000000",
                "mail": "picalamaravilla@casigol.com",
                "whatsapp": "00000000"
            }
            """;
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/juridico")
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
                .andDo(print())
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
    @Test
    void findAllDonantes_SinFiltroSoloHumanos_ok() throws Exception {
        MvcResult altaDonanteHumano1 = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
                .andDo(print())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andExpect(status().isCreated())
                .andReturn();
        MvcResult altaDonanteHumano2 = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();

        mockMvc.perform(get("/donantes"))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("El Diego"))
                .andExpect(jsonPath("$[1].nombre").value("Lionel Scaloni"));
    }
    @Test
    void findAllDonantes_ConFiltroHumanos_ok() throws Exception {
        MvcResult altaDonanteHumano1 = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
                .andDo(print())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andExpect(status().isCreated())
                .andReturn();
        MvcResult altaDonanteHumano2 = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();

        mockMvc.perform(get("/donantes?tipo=humano"))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("El Diego"))
                .andExpect(jsonPath("$[1].nombre").value("Lionel Scaloni"));
    }
}
