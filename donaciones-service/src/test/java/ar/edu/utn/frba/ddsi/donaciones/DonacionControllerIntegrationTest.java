package ar.edu.utn.frba.ddsi.donaciones;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("default")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DonacionControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext).build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Helper para presembrar Donante, Categoria y Subcategoria en BD antes de crear donaciones.
     */
    private void prepararEntidadesBaseEnBD(Long idDonante, Long idCategoria, Long idSubcategoria) {
        try {
            entityManager.createNativeQuery(
                    "INSERT INTO donante (id, tipo_donante, nombreorazon_social, fecha_registro) " +
                            "VALUES (:idDonante, 'HUMANO', 'Donante de Prueba', CURRENT_DATE) " +
                            "ON DUPLICATE KEY UPDATE nombreorazon_social = 'Donante de Prueba'"
            ).setParameter("idDonante", idDonante).executeUpdate();

            entityManager.createNativeQuery(
                    "INSERT INTO categoria (id, nombre) " +
                            "VALUES (:idCategoria, 'Alimentos') " +
                            "ON DUPLICATE KEY UPDATE nombre = 'Alimentos'"
            ).setParameter("idCategoria", idCategoria).executeUpdate();

            entityManager.createNativeQuery(
                            "INSERT INTO subcategoria (id, categoria_id, nombre, unidad) " +
                                    "VALUES (:idSubcategoria, :idCategoria, 'Perecederos', 'KILOGRAMOS') " +
                                    "ON DUPLICATE KEY UPDATE nombre = 'Perecederos'"
                    ).setParameter("idSubcategoria", idSubcategoria)
                    .setParameter("idCategoria", idCategoria)
                    .executeUpdate();

            entityManager.flush();
            entityManager.clear();
        } catch (Exception e) {
            // Ignorar en caso de que ya existan registros dentro de la misma transacción
        }
    }

    private SubcategoriaRequest crearSubcategoriaRequest(Long idSubcategoria, Long idCategoria) {
        CategoriaRequest categoriaRequest = new CategoriaRequest(idCategoria, "Alimentos");
        return new SubcategoriaRequest(idSubcategoria, categoriaRequest, "Perecederos", "KILOGRAMOS");
    }

    @Test
    @Order(1)
    @DisplayName("POST /donaciones - Debería crear una donación e impactar en la base de datos")
    @Transactional
    void testCreate_ShouldPersistDonacionInDatabase() throws Exception {
        Long idDonante = 1L;
        Long idCategoria = 1L;
        Long idSubcategoria = 1L;
        prepararEntidadesBaseEnBD(idDonante, idCategoria, idSubcategoria);

        SubcategoriaRequest subcategoriaRequest = crearSubcategoriaRequest(idSubcategoria, idCategoria);

        // TipoBienEnum válido en el dominio: PERECEDERO, NORMAL o ESTADO_USO
        BienRequest bienRequest = new BienRequest(
                null,
                subcategoriaRequest,
                "Harina de Trigo 1kg",
                "/fotos/harina.jpg",
                "PERECEDERO",
                LocalDate.of(2026, 12, 31),
                false
        );

        DonacionRequest donacionRequest = new DonacionRequest(
                null,
                idDonante,
                "Donación de alimentos de primera necesidad",
                List.of(bienRequest)
        );

        MvcResult result = mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donacionRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDonacion").exists())
                .andExpect(jsonPath("$.descripcion").value("Donación de alimentos de primera necesidad"))
                .andReturn();

        entityManager.flush();
        Number count = (Number) entityManager.createQuery("SELECT COUNT(d) FROM Donacion d").getSingleResult();
        assertThat(count.longValue()).isGreaterThan(0L);
    }

    @Test
    @Order(2)
    @DisplayName("GET /donaciones - Debería obtener el listado de donaciones con filtros de fecha")
    void testFindAll_ShouldReturnDonacionesCollection() throws Exception {
        mockMvc.perform(get("/donaciones")
                        .param("fechaInicio", "2026-01-01")
                        .param("fechaFin", "2026-12-31")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donaciones").isArray());
    }

    @Test
    @Order(3)
    @DisplayName("GET /donaciones/{idDonacion} - Debería obtener una donación por ID")
    @Transactional
    void testFindByID_ShouldReturnDonacion() throws Exception {
        Long idDonante = 1L;
        Long idCategoria = 1L;
        Long idSubcategoria = 1L;
        prepararEntidadesBaseEnBD(idDonante, idCategoria, idSubcategoria);

        SubcategoriaRequest subcategoriaRequest = crearSubcategoriaRequest(idSubcategoria, idCategoria);
        BienRequest bienRequest = new BienRequest(null, subcategoriaRequest, "Leche 1L", "/fotos/leche.jpg", "PERECEDERO", LocalDate.of(2026, 12, 31), false);
        DonacionRequest donacionRequest = new DonacionRequest(null, idDonante, "Donación Leche", List.of(bienRequest));

        String jsonResponse = mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donacionRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long idDonacionCreada = objectMapper.readTree(jsonResponse).get("idDonacion").asLong();

        mockMvc.perform(get("/donaciones/{idDonacion}", idDonacionCreada)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @Order(4)
    @DisplayName("GET /donaciones/{idDonacion}/segmentadas - Debería obtener donaciones segmentadas asociadas")
    @Transactional
    void testFindDonacionesSegmentadas_ShouldReturnSegmentadas() throws Exception {
        Long idDonante = 1L;
        Long idCategoria = 1L;
        Long idSubcategoria = 1L;
        prepararEntidadesBaseEnBD(idDonante, idCategoria, idSubcategoria);

        SubcategoriaRequest subcategoriaRequest = crearSubcategoriaRequest(idSubcategoria, idCategoria);
        BienRequest bienRequest = new BienRequest(null, subcategoriaRequest, "Arroz 1kg", "/fotos/arroz.jpg", "PERECEDERO", LocalDate.of(2026, 12, 31), false);
        DonacionRequest donacionRequest = new DonacionRequest(null, idDonante, "Donación Arroz", List.of(bienRequest));

        String jsonResponse = mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donacionRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long idDonacionCreada = objectMapper.readTree(jsonResponse).get("idDonacion").asLong();

        mockMvc.perform(get("/donaciones/{idDonacion}/segmentadas", idDonacionCreada)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDonacion").value(idDonacionCreada));
    }

    @Test
    @Order(5)
    @DisplayName("PUT /donaciones/{idDonacion} - Debería actualizar una donación e impactar en DB")
    @Transactional
    void testUpdate_ShouldUpdateDonacionInDatabase() throws Exception {
        Long idDonante = 1L;
        Long idCategoria = 1L;
        Long idSubcategoria = 1L;
        prepararEntidadesBaseEnBD(idDonante, idCategoria, idSubcategoria);

        SubcategoriaRequest subcategoriaInicial = crearSubcategoriaRequest(idSubcategoria, idCategoria);
        BienRequest bienInicial = new BienRequest(null, subcategoriaInicial, "Fideos 500g", "/fotos/fideos.jpg", "PERECEDERO", LocalDate.of(2026, 12, 31), false);
        DonacionRequest requestInicial = new DonacionRequest(null, idDonante, "Donación inicial", List.of(bienInicial));

        String responseStr = mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInicial)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long idDonacionExistente = objectMapper.readTree(responseStr).get("idDonacion").asLong();

        SubcategoriaRequest subcategoriaUpdate = crearSubcategoriaRequest(idSubcategoria, idCategoria);
        BienRequest bienUpdate = new BienRequest(null, subcategoriaUpdate, "Camperas", "/fotos/camperas.jpg", "ESTADO_USO", null, false);
        DonacionRequest requestActualizacion = new DonacionRequest(idDonacionExistente, idDonante, "Donación actualizada con ropa de abrigo", List.of(bienUpdate));

        mockMvc.perform(put("/donaciones/{idDonacion}", idDonacionExistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestActualizacion)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Donación actualizada con ropa de abrigo"));

        entityManager.flush();
        Object donacionActualizada = entityManager.find(
                Class.forName("ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion"),
                idDonacionExistente
        );
        assertThat(donacionActualizada).isNotNull();
    }

    @Test
    @Order(6)
    @DisplayName("POST /donaciones/propuestas-asignacion - Debería ejecutar el proceso de matchmaking")
    void testGenerarTodasLasPropuestasDeAsignacion_ShouldExecuteProcess() throws Exception {
        mockMvc.perform(post("/donaciones/propuestas-asignacion")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @Order(7)
    @DisplayName("PATCH /donaciones/propuestas-asignacion/{idPropuesta} - Debería confirmar la asignación")
    void testConfirmarAsignacion_ShouldConfirmPropuesta() throws Exception {
        Long idPropuestaExistente = 1L;

        mockMvc.perform(patch("/donaciones/propuestas-asignacion/{idPropuesta}", idPropuestaExistente)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @Order(8)
    @DisplayName("DELETE /donaciones/{idDonacion} - Debería eliminar la donación de la base de datos")
    @Transactional
    void testDelete_ShouldRemoveDonacionFromDatabase() throws Exception {
        Long idDonante = 1L;
        Long idCategoria = 1L;
        Long idSubcategoria = 1L;
        prepararEntidadesBaseEnBD(idDonante, idCategoria, idSubcategoria);

        SubcategoriaRequest subcategoriaRequest = crearSubcategoriaRequest(idSubcategoria, idCategoria);
        BienRequest bienRequest = new BienRequest(null, subcategoriaRequest, "Agua 5L", "/fotos/agua.jpg", "PERECEDERO", LocalDate.of(2026, 12, 31), false);
        DonacionRequest donacionRequest = new DonacionRequest(null, idDonante, "Donación a eliminar", List.of(bienRequest));

        String responseStr = mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donacionRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long idDonacionAEliminar = objectMapper.readTree(responseStr).get("idDonacion").asLong();

        mockMvc.perform(delete("/donaciones/{idDonacion}", idDonacionAEliminar)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        entityManager.flush();
        Object donacionEliminada = entityManager.find(
                Class.forName("ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion"),
                idDonacionAEliminar
        );
        assertThat(donacionEliminada).isNull();
    }
}
