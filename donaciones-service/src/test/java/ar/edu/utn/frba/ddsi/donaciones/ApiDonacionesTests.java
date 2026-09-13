package ar.edu.utn.frba.ddsi.donaciones;

import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
public class ApiDonacionesTests {
    String pathArchivoDonantes = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM.csv";
    String pathArchivoDonantesReducido = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM_subconjunto.csv";
    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;
    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private final String requestImportacion = """
            {
                "path": "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM_subconjunto.csv"
            }
            """;
    private final String requestBodyHumano1_completo = """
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
    // al menos el nombre, el numero de documento y el tipo de contacto preferido coincidiendo con el contacto
    private final String requestBodyHumano1_obligatorio = """
            {
                "nombre": "El Diego",
                "numeroDocumento": 1010101010,
                "tipoContactoPreferido": "MAIL",
                "mail": "eldiego@goldelsiglo.com"
            }
            """;
    private final String requestBodyHumano1_conNulos = """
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
    private final String requestBodyHumano2_completo = """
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
    private final String requestBodyJuridico1_completo = """
        {
            "nombre": "Blanquiceleste S.A.",
            "cuil": "19831218",
            "tipoJuridico": "EMPRESA",
            "rubro": "Futbol",
            "tipoContactoPreferido": "MAIL",
            "telefono": "00000000",
            "mail": "picalamaravilla@casigol.com",
            "whatsapp": "00000000",
            "representantes": [1, 2]
        }
        """;
    private final String requestBodyJuridico2_completo = """
        {
            "nombre": "Libra",
            "cuil": "200000000",
            "tipoJuridico": "ong",
            "rubro": "Criptoactivos Muy Legales Y Para Nada Una Estafa",
            "tipoContactoPreferido": "Telefono",
            "telefono": "200000000",
            "mail": "el3tambienmelollevo@saludos.com",
            "whatsapp": "200000000",
            "representantes": [3, 4]
        }
        """;
    private final String requestBodyJuridico1_obligatorio = """
        {
            "nombre": "Blanquiceleste S.A.",
            "cuil": "19831218",
            "tipoContactoPreferido": "MAIL",
            "mail": "picalamaravilla@casigol.com"
        }
        """;
    private final String requestBodyJuridico1_conNulos = """
        {
            "nombre": "Blanquiceleste S.A.",
            "cuil": "19831218",
            "tipoJuridico": null,
            "rubro": null,
            "tipoContactoPreferido": "MAIL",
            "telefono": null,
            "mail": "picalamaravilla@casigol.com",
            "whatsapp": null,
            "representantes": null
        }
        """;
    private final String requestBodyRepresentante1_completo = """
            {
                "nombre": "Leo Messi",
                "tipoContactoPreferido": "MAIL",
                "telefono": "1010101010",
                "mail": "leito@8balonesdeoro.com",
                "whatsapp": "1010101010"
            }
            """;
    private final String requestBodyRepresentante1_conNulos = """
            {
                "nombre": "Leo Messi",
                "tipoContactoPreferido": "MAIL",
                "telefono": null,
                "mail": "leito@8balonesdeoro.com",
                "whatsapp": null
            }
            """;
    private final String requestBodyRepresentante1_obligatorio = """
            {
                "nombre": "Leo Messi",
                "tipoContactoPreferido": "MAIL",
                "mail": "leito@8balonesdeoro.com"
            }
            """;
    private final String requestBodyRepresentante2_completo = """
            {
                "nombre": "Ronaldinho",
                "tipoContactoPreferido": "MAIL",
                "telefono": "1010101010",
                "mail": "chanchomatabalondeoro@8jogobonito.com",
                "whatsapp": "1010101010"
            }
            """;
    private final String requestEntidadBeneficiaria1_completo = """
            {
                "razonSocial": "EB Prueba 1",
                "direccion": "Calle Falsa 123",
                "representantes": [1,2],
                "solicitudes": [1,2]
            }
            """;
    private final String requestEntidadBeneficiaria1_conNulos = """
            {
                "razonSocial": "EB Prueba 1",
                "direccion": "Calle Falsa 123",
                "representantes": null,
                "solicitudes": null
            }
            """;
    private final String requestEntidadBeneficiaria1_obligatorio = """
            {
                "razonSocial": "EB Prueba 1",
                "direccion": "Calle Falsa 123",
            }
            """;
    private final String requestEntidadBeneficiaria2_completo = """
            {
                "razonSocial": "Otra Entidad Beneficiaria",
                "direccion": "Mozart 2300",
                "representantes": [3,4],
                "solicitudes": [3,4]
            }
            """;
    private final String requestBienPerecedero_completo = """
            {
            "descripcion": "descripcion bien Perecedero",
            "path_foto": "Path Bien Perecedero",
            "subcategoria": "arroz",
            "tipoBien": "perecedero",
            "fechaVencimiento": "2001-12-19",
            "usado": null
            }""";
    private final String requestBienNormal_completo = """
            {
            "descripcion": "descripcion bien Normal",
            "path_foto": "Path Bien Normal",
            "subcategoria": "lapiz",
            "tipoBien": "normal"
            }""";
    private final String requestBienEstadoDeUso_completo = """
            {
            "descripcion": "descripcion bien EstadoDeUso",
            "path_foto": "Path Bien EstadoDeUso",
            "subcategoria": "silla",
            "tipoBien": "estado_uso"
            }""";
    private final String requestDonacion1_completo = """
            {
            "idDonante",
            "descripcion": "Descripcion Donacion 1",
            "donaciones": [1,2],
            "fecha": "2026-05-25"
            }""";
    private final String requestItemDonacion1_completo = """
            {
            "idBien": 1,
            "cantidad": 10,
            "unidad": "unidad"
            }
            """;
    private final String requestItemDonacion2_completo = """
            {
            "idBien": 2,
            "cantidad": 20,
            "unidad": "unidad"
            }
            """;
    private final String requestEstadoItemDonacion_Asignada = """
            {
            "estado": "asignada"
            }
            """;
    private final String requestEstadoItemDonacion_Deposito = """
            {
            "estado": "en_deposito"
            }
            """;
    private final String requestEstadoItemDonacion_Lista = """
            {
            "estado": "lista"
            }
            """;
    private final String requestEstadoItemDonacion_EnCamino = """
            {
            "estado": "en_camino"
            }
            """;
    private final String requestEstadoItemDonacion_Entregada = """
            {
            "estado": "entregada"
            }
            """;
    private final String requestEstadoItemDonacion_Fallida = """
            {
            "estado": "entrega_fallida"
            }
            """;
    private final String requestNecesidad1 = """
            {
            "idBien": 1,
            "cantidad": 10,
            "unidad": "unidad"
            }""";
    private final String requestNecesidad2 = """
            {
            "idBien": 2,
            "cantidad": 20,
            "unidad": "unidad"
            }""";
    private final String requestSolicitud1 = """
            {
            "necesidades": [1,2],
            "tipoSolicitud": "extraordinaria",
            "fechaRegistro": "2026-05-01",
            "tipoPlazoSolicitud": "inmediato"
            }
            """;
    private final String requestSolicitud2 = """
            {
            "necesidades": [1,2],
            "tipoSolicitud": "recurrente",
            "fechaRegistro": "2026-05-01",
            "tipoPlazoSolicitud": "quincenal"
            }
            """;
    private final String requestSolicitud3 = """
            {
            "necesidades": [1],
            "tipoSolicitud": "recurrente",
            "fechaRegistro": "2026-05-01",
            "tipoPlazoSolicitud": "mensual"
            }
            """;
    private final String requestSolicitud4 = """
            {
            "necesidades": [2],
            "tipoSolicitud": "extraordinaria",
            "fechaRegistro": "2026-05-01",
            "tipoPlazoSolicitud": "mensual"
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String donanteBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
    void altaDonanteHumano_CamposConNulos_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andReturn();
        String donanteBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value(nullValue()))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value(nullValue()))
                .andExpect(jsonPath("$.direccion").value(nullValue()))
                .andExpect(jsonPath("$.telefono").value(nullValue()))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value(nullValue()))
                .andReturn();
    }
    @Test
    void altaDonanteHumano_CamposObligatorios_ok() throws Exception {
        MvcResult altaDonanteHumano = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andReturn();
        String donanteBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String donanteBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        MvcResult updateDonanteHumano = mockMvc.perform(put("/donantes/humano/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano2_completo))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andReturn();
        String donanteBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        MvcResult updateDonanteHumano = mockMvc.perform(put("/donantes/humano/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano2_completo))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String donanteBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        MvcResult updateDonanteHumano = mockMvc.perform(put("/donantes/humano/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_obligatorio))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("El Diego"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1960-10-30"))
                .andExpect(jsonPath("$.numeroDocumento").value(1010101010))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Segurola y La Habana 4310 7mo piso"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("eldiego@goldelsiglo.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String donanteBody = altaDonanteHumano.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        mockMvc.perform(delete("/donantes/{idDonante}", donanteID))
                .andDo(print())
                .andExpect(status().isNoContent());
    }
    @Test
    void altaRepresentante_ok() throws Exception {
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String representanteBody = altaRepresentante.getResponse().getContentAsString();
        Number representanteIDNumero = JsonPath.read(representanteBody, "$.id");
        long representanteID = representanteIDNumero.longValue();
        mockMvc.perform(get("/representantes/{idRepresentante}", representanteID))
                .andDo(print())
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
    }
    @Test
    void findAllRepresentantes_ok() throws Exception {
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante2 = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ronaldinho"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("chanchomatabalondeoro@8jogobonito.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        mockMvc.perform(get("/representantes"))
                .andDo(print())
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.length()").value(Matchers.greaterThan(1)))
                .andExpect(jsonPath("$[0].nombre").value("Leo Messi"))
                .andExpect(jsonPath("$[1].nombre").value("Ronaldinho"))
                .andReturn();
    }
    @Test
    void deleteRepresentante_ok() throws Exception {
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        String representanteBody = altaRepresentante.getResponse().getContentAsString();
        Number representanteIDNumero = JsonPath.read(representanteBody, "$.id");
        long representanteID = representanteIDNumero.longValue();
        mockMvc.perform(delete("/representantes/{idRepresentante}", representanteID))
                .andDo(print())
                .andExpect(status().isNoContent());
    }
    @Test
    void altaDonanteJuridico_TodosLosCampos_ok() throws Exception {
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante2= mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ronaldinho"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("chanchomatabalondeoro@8jogobonito.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaDonanteJuridico = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.tipoJuridico").value("EMPRESA"))
                .andExpect(jsonPath("$.rubro").value("Futbol"))
                .andExpect(jsonPath("$.telefono").value("00000000"))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andExpect(jsonPath("$.whatsapp").value("00000000"))
                .andExpect(jsonPath("$.representantes.length()").value(greaterThan(1)))
                .andReturn();
        String donanteBody = altaDonanteJuridico.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.tipoJuridico").value("EMPRESA"))
                .andExpect(jsonPath("$.rubro").value("Futbol"))
                .andExpect(jsonPath("$.telefono").value("00000000"))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andExpect(jsonPath("$.whatsapp").value("00000000"))
                .andExpect(jsonPath("$.representantes.length()").value(greaterThan(1)))
                .andReturn();
    }
    @Test
    void altaDonanteJuridico_CamposConNulos_ok() throws Exception {
        MvcResult altaDonanteJuridico = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_conNulos))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        String donanteBody = altaDonanteJuridico.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.tipoJuridico").value("EMPRESA"))
                .andExpect(jsonPath("$.rubro").value(nullValue()))
                .andExpect(jsonPath("$.telefono").value(nullValue()))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andExpect(jsonPath("$.whatsapp").value(nullValue()))
                .andExpect(jsonPath("$.representantes.length()").value(0))
                .andReturn();
    }
    @Test
    void altaDonanteJuridico_CamposObligatorios_ok() throws Exception {
        MvcResult altaDonanteJuridico = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        String donanteBody = altaDonanteJuridico.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
    }
    @Test
    void updateDonanteJuridico_TodosLosCampos_ok() throws Exception {
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante2= mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ronaldinho"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("chanchomatabalondeoro@8jogobonito.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante3 = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante4 = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ronaldinho"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("chanchomatabalondeoro@8jogobonito.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaDonanteJuridico = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.tipoJuridico").value("EMPRESA"))
                .andExpect(jsonPath("$.rubro").value("Futbol"))
                .andExpect(jsonPath("$.telefono").value("00000000"))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andExpect(jsonPath("$.whatsapp").value("00000000"))
                .andExpect(jsonPath("$.representantes.length()").value(greaterThan(1)))
                .andReturn();


        String donanteBody = altaDonanteJuridico.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        MvcResult updateDonanteJuridico = mockMvc.perform(put("/donantes/juridico/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico2_completo))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Libra"))
                .andExpect(jsonPath("$.cuil").value(200000000))
                .andExpect(jsonPath("$.tipoJuridico").value("ONG"))
                .andExpect(jsonPath("$.rubro").value("Criptoactivos Muy Legales Y Para Nada Una Estafa"))
                .andExpect(jsonPath("$.telefono").value("200000000"))
                .andExpect(jsonPath("$.mail").value("el3tambienmelollevo@saludos.com"))
                .andExpect(jsonPath("$.whatsapp").value("200000000"))
                .andExpect(jsonPath("$.representantes.length()").value(2))
                .andReturn();
    }
    @Test
    void updateDonanteJuridico_ObligatorioATodos_ok() throws Exception {
        MvcResult altaDonanteJuridico = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        String donanteBody = altaDonanteJuridico.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante2 = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ronaldinho"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("chanchomatabalondeoro@8jogobonito.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante3 = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante4 = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ronaldinho"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("chanchomatabalondeoro@8jogobonito.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult updateDonanteJuridico = mockMvc.perform(put("/donantes/juridico/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico2_completo))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Libra"))
                .andExpect(jsonPath("$.cuil").value(200000000))
                .andExpect(jsonPath("$.tipoJuridico").value("ONG"))
                .andExpect(jsonPath("$.rubro").value("Criptoactivos Muy Legales Y Para Nada Una Estafa"))
                .andExpect(jsonPath("$.telefono").value("200000000"))
                .andExpect(jsonPath("$.mail").value("el3tambienmelollevo@saludos.com"))
                .andExpect(jsonPath("$.whatsapp").value("200000000"))
                .andExpect(jsonPath("$.representantes.length()").value(2))
                .andReturn();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Libra"))
                .andExpect(jsonPath("$.cuil").value(200000000))
                .andExpect(jsonPath("$.tipoJuridico").value("ONG"))
                .andExpect(jsonPath("$.rubro").value("Criptoactivos Muy Legales Y Para Nada Una Estafa"))
                .andExpect(jsonPath("$.telefono").value("200000000"))
                .andExpect(jsonPath("$.mail").value("el3tambienmelollevo@saludos.com"))
                .andExpect(jsonPath("$.whatsapp").value("200000000"))
                .andExpect(jsonPath("$.representantes.length()").value(2))
                .andReturn();
    }
    @Test
    void updateDonanteJuridico_TodosAObligatorio_ok() throws Exception {
        MvcResult altaRepresentante = mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Leo Messi"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("leito@8balonesdeoro.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaRepresentante2= mockMvc.perform(post("/representantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyRepresentante2_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ronaldinho"))
                .andExpect(jsonPath("$.telefono").value("1010101010"))
                .andExpect(jsonPath("$.mail").value("chanchomatabalondeoro@8jogobonito.com"))
                .andExpect(jsonPath("$.whatsapp").value("1010101010"))
                .andReturn();
        MvcResult altaDonanteJuridico = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.tipoJuridico").value("EMPRESA"))
                .andExpect(jsonPath("$.rubro").value("Futbol"))
                .andExpect(jsonPath("$.telefono").value("00000000"))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andExpect(jsonPath("$.whatsapp").value("00000000"))
                .andExpect(jsonPath("$.representantes.length()").value(greaterThan(1)))
                .andReturn();
        String donanteBody = altaDonanteJuridico.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();

        MvcResult updateDonanteJuridico = mockMvc.perform(put("/donantes/juridico/{idDonante}", donanteID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();

        mockMvc.perform(get("/donantes/{idDonante}", donanteID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.tipoJuridico").value(nullValue()))
                .andExpect(jsonPath("$.rubro").value(nullValue()))
                .andExpect(jsonPath("$.telefono").value(nullValue()))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andExpect(jsonPath("$.whatsapp").value(nullValue()))
                .andExpect(jsonPath("$.representantes.length()").value(0))
                .andReturn();
    }
    @Test
    void deleteDonanteJuridico_ok() throws Exception {
        MvcResult altaDonanteJuridico = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        String donanteBody = altaDonanteJuridico.getResponse().getContentAsString();
        Number donanteIDNumero = JsonPath.read(donanteBody, "$.id");
        long donanteID = donanteIDNumero.longValue();
        mockMvc.perform(delete("/donantes/{idDonante}", donanteID))
                .andDo(print())
                .andExpect(status().isNoContent());
    }
    @Test
    void findAllDonantes_SinFiltroSoloHumanos_ok() throws Exception {
        MvcResult altaDonanteHumano1 = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.length()").value(Matchers.greaterThan(1)))
                .andExpect(jsonPath("$[0].nombre").value("El Diego"))
                .andExpect(jsonPath("$[1].nombre").value("Lionel Scaloni"));
    }
    @Test
    void findAllDonantes_SinFiltroSoloJuridicos_ok() throws Exception {
        MvcResult altaDonanteJuridico1 = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        MvcResult altaDonanteJuridico2 = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();

        mockMvc.perform(get("/donantes"))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.length()").value(Matchers.greaterThan(1)))
                .andExpect(jsonPath("$[0].nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$[1].nombre").value("Blanquiceleste S.A."));
    }
    @Test
    void findAllDonantes_SinFiltroHumanosYJuridicos_ok() throws Exception {
        MvcResult altaDonanteHumano1 = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();
        MvcResult altaDonanteJuridico1 = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        MvcResult altaDonanteJuridico2 = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        mockMvc.perform(get("/donantes"))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].nombre").value("El Diego"))
                .andExpect(jsonPath("$[1].nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$[2].nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$[3].nombre").value("Blanquiceleste S.A."))
                .andReturn();
    }
    @Test
    void findAllDonantes_ConFiltroHumanosYJuridicos_ok() throws Exception {
        MvcResult altaDonanteHumano1 = mockMvc.perform(post("/donantes/humano")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyHumano1_completo))
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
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
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.fechaDeNacimiento").value("1978-05-16"))
                .andExpect(jsonPath("$.numeroDocumento").value(543625212))
                .andExpect(jsonPath("$.genero").value("M"))
                .andExpect(jsonPath("$.direccion").value("Pujato"))
                .andExpect(jsonPath("$.telefono").value("543625212"))
                .andExpect(jsonPath("$.mail").value("lioscaloni@scaloneta.com"))
                .andExpect(jsonPath("$.whatsapp").value("543625212"))
                .andReturn();
        MvcResult altaDonanteJuridico1 = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        MvcResult altaDonanteJuridico2 = mockMvc.perform(post("/donantes/juridico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBodyJuridico1_obligatorio))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$.cuil").value(19831218))
                .andExpect(jsonPath("$.mail").value("picalamaravilla@casigol.com"))
                .andReturn();
        mockMvc.perform(get("/donantes?tipo=humano"))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("El Diego"))
                .andExpect(jsonPath("$[1].nombre").value("Lionel Scaloni"))
                .andReturn();
        mockMvc.perform(get("/donantes?tipo=juridico"))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Blanquiceleste S.A."))
                .andExpect(jsonPath("$[1].nombre").value("Blanquiceleste S.A."))
                .andReturn();
    }
    @Test
    void importoDonantes_ok() throws Exception {
        MvcResult importacion = mockMvc.perform(post("/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestImportacion))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cantidadImportada").isNumber())
                .andExpect(jsonPath("$.path").value(pathArchivoDonantesReducido))
                .andExpect(jsonPath("$.cantidadImportada").value(3))
                .andReturn();
        mockMvc.perform(get("/donantes"))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].nombre").value("Ana Navarro"))
                .andExpect(jsonPath("$[1].nombre").value("Santa Fe Industrial Fundación"))
                .andExpect(jsonPath("$[2].nombre").value("Santa Fe Industrial S.R.L."))
                .andReturn();
    }
    @Test
    void laDonacionCambiaDeEstado_ok() throws Exception{
        MvcResult bien = mockMvc.perform(post("/bienes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBienPerecedero_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.descripcion").value("descripcion bien Perecedero"))
                .andExpect(jsonPath("$.path_foto").value("Path Bien Perecedero"))
                .andExpect(jsonPath("$.subcategoria").value("arroz"))
                .andExpect(jsonPath("$.tipoBien").value("PERECEDERO"))
                .andExpect(jsonPath("$.fechaVencimiento").value("2001-12-19"))
                .andExpect(jsonPath("$.usado").value(nullValue()))
                .andReturn();
        String bienBody = bien.getResponse().getContentAsString();
        Number bienIDNumero = JsonPath.read(bienBody, "$.id");
        long bienID = bienIDNumero.longValue();
        mockMvc.perform(get("/bienes/{idBien}", bienID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.descripcion").value("descripcion bien Perecedero"))
                .andExpect(jsonPath("$.path_foto").value("Path Bien Perecedero"))
                .andExpect(jsonPath("$.subcategoria").value("arroz"))
                .andExpect(jsonPath("$.tipoBien").value("PERECEDERO"))
                .andExpect(jsonPath("$.fechaVencimiento").value("2001-12-19"))
                .andExpect(jsonPath("$.usado").value(nullValue()))
                .andReturn();
        MvcResult itemDonacion = mockMvc.perform(post("/items-donados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestItemDonacion1_completo))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitudResponse").isNumber())
                .andExpect(jsonPath("$.cantidad").value(10))
                .andExpect(jsonPath("$.unidad").value("UNIDAD"))
                .andExpect(jsonPath("$.estado").value("EN_DEPOSITO"))
                .andReturn();
        String itemDonacionBody = itemDonacion.getResponse().getContentAsString();
        Number itemDonacionIDNumero = JsonPath.read(itemDonacionBody, "$.id");
        long itemDonacionID = itemDonacionIDNumero.longValue();
        mockMvc.perform(get("/items-donados/{idItem}", itemDonacionID))
                .andExpect(status().isFound())
                .andDo(print())
                .andExpect(jsonPath("$.cantidad").value(10))
                .andExpect(jsonPath("$.unidad").value("UNIDAD"))
                .andExpect(jsonPath("$.estado").value("EN_DEPOSITO"))
                .andReturn();
        mockMvc.perform(put("/items-donados/{idItem}/actualizar-estado", itemDonacionID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestEstadoItemDonacion_Asignada))
                .andExpect(status().isAccepted())
                .andDo(print())
                .andExpect(jsonPath("$.cantidad").value(10))
                .andExpect(jsonPath("$.unidad").value("UNIDAD"))
                .andExpect(jsonPath("$.estado").value("ASIGNADA"))
                .andReturn();
        mockMvc.perform(put("/items-donados/{idItem}/actualizar-estado", itemDonacionID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestEstadoItemDonacion_Lista))
                .andExpect(status().isAccepted())
                .andDo(print())
                .andExpect(jsonPath("$.cantidad").value(10))
                .andExpect(jsonPath("$.unidad").value("UNIDAD"))
                .andExpect(jsonPath("$.estado").value("LISTA"))
                .andReturn();
    }
}
