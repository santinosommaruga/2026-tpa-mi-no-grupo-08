package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("default")
public class DonacionCompletaIntegrationTest {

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
     * Presiembra en base de datos de un Donante Jurídico completo con todas sus columnas,
     * junto a Categoria y Subcategoria.
     */
    private void sembrarEntidadesCompletasEnBD(Long idDonante, Long idCategoria, Long idSubcategoria) {
        try {
            // 1. Donante Jurídico completo
            entityManager.createNativeQuery(
                "INSERT INTO donante (id, nombreorazon_social, documentoocuil, tipo_donante, fecha_registro, fecha_nacimiento, genero, direccion, tipo_juridico, rubro) " +
                "VALUES (:id, 'Empresa Logística Donante S.A.', 30712345678, 'JURIDICO', CURRENT_DATE, '1995-04-12', 'M', 'Av. Medrano 951, CABA', 'EMPRESA', 'Alimentos y Bebidas') " +
                "ON DUPLICATE KEY UPDATE nombreorazon_social = 'Empresa Logística Donante S.A.'"
            )
            .setParameter("id", idDonante)
            .executeUpdate();

            // 2. Categoria completa
            entityManager.createNativeQuery(
                "INSERT INTO categoria (id, nombre) VALUES (:id, 'Alimentos Frescos y Refrigerados') " +
                "ON DUPLICATE KEY UPDATE nombre = 'Alimentos Frescos y Refrigerados'"
            )
            .setParameter("id", idCategoria)
            .executeUpdate();

            // 3. Subcategoria completa con unidad
            entityManager.createNativeQuery(
                "INSERT INTO subcategoria (id, categoria_id, nombre, unidad) VALUES (:id, :catId, 'Lácteos y Derivados', 'LITROS') " +
                "ON DUPLICATE KEY UPDATE nombre = 'Lácteos y Derivados'"
            )
            .setParameter("id", idSubcategoria)
            .setParameter("catId", idCategoria)
            .executeUpdate();

            entityManager.flush();
            entityManager.clear(); // Limpia la caché de JPA para forzar lectura limpia desde BD
        } catch (Exception e) {
            System.err.println("Advertencia durante la presiembra en DB: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("POST /donaciones - Crear Donación con TODOS los campos poblados en Donante, Bien, Subcategoría y Categoría")
    @Transactional
    void testCreate_DonacionConTodosLosDatosPosibles_ShouldPersistFullGraphInDatabase() throws Exception {
        // Arrange
        Long idDonante = 100L;
        Long idCategoria = 100L;
        Long idSubcategoria = 100L;

        sembrarEntidadesCompletasEnBD(idDonante, idCategoria, idSubcategoria);

        // Construir jerarquía completa de DTOs con todas las columnas/propiedades pobladas
        CategoriaRequest categoriaRequest = new CategoriaRequest(
                idCategoria,
                "Alimentos Frescos y Refrigerados"
        );

        SubcategoriaRequest subcategoriaRequest = new SubcategoriaRequest(
                idSubcategoria,
                categoriaRequest,
                "Lácteos y Derivados",
                "LITROS"
        );

        // Bien 1: Perecedero con fecha de vencimiento y fotos
        BienRequest bien1 = new BienRequest(
                null,
                subcategoriaRequest,
                "Leche Entera Larga Vida 1L - Pack de 12 unidades",
                "/uploads/bienes/leche_pack12.jpg",
                "PERECEDERO",
                LocalDate.of(2026, 12, 31),
                false
        );

        // Bien 2: Estado de uso / Usado
        BienRequest bien2 = new BienRequest(
                null,
                subcategoriaRequest,
                "Contenedor Térmico Industrial para Transporte 50L",
                "/uploads/bienes/contenedor_50l.jpg",
                "ESTADO_USO",
                null,
                true
        );

        DonacionRequest donacionRequest = new DonacionRequest(
                null,
                idDonante,
                "Donación completa de lácteos y equipamiento de transporte refrigerado",
                List.of(bien1, bien2)
        );

        // Act: Ejecutar POST /donaciones
        MvcResult result = mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donacionRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                // Assert HTTP Response JSON con todas las ramas de respuesta
                .andExpect(jsonPath("$.idDonacion").exists())
                .andExpect(jsonPath("$.idDonante").value(idDonante))
                .andExpect(jsonPath("$.descripcion").value("Donación completa de lácteos y equipamiento de transporte refrigerado"))
                .andExpect(jsonPath("$.fechaRegistro").exists())
                .andExpect(jsonPath("$.bienes").isArray())
                .andExpect(jsonPath("$.bienes.length()").value(2))
                // Validar atributos completos del Bien 1
                .andExpect(jsonPath("$.bienes[0].descripcion").value("Leche Entera Larga Vida 1L - Pack de 12 unidades"))
                .andExpect(jsonPath("$.bienes[0].path_foto").value("/uploads/bienes/leche_pack12.jpg"))
                .andExpect(jsonPath("$.bienes[0].tipoBien").value("PERECEDERO"))
                .andExpect(jsonPath("$.bienes[0].fechaVencimiento").value("2026-12-31"))
                .andExpect(jsonPath("$.bienes[0].usado").value(false))
                .andExpect(jsonPath("$.bienes[0].subcategoriaResponse.idSubcategoria").value(idSubcategoria))
                .andExpect(jsonPath("$.bienes[0].subcategoriaResponse.nombre").value("Lácteos y Derivados"))
                .andExpect(jsonPath("$.bienes[0].subcategoriaResponse.unidad").value("LITROS"))
                .andExpect(jsonPath("$.bienes[0].subcategoriaResponse.categoriaResponse.idCategoria").value(idCategoria))
                .andExpect(jsonPath("$.bienes[0].subcategoriaResponse.categoriaResponse.nombre").value("Alimentos Frescos y Refrigerados"))
                // Validar atributos completos del Bien 2
                .andExpect(jsonPath("$.bienes[1].descripcion").value("Contenedor Térmico Industrial para Transporte 50L"))
                .andExpect(jsonPath("$.bienes[1].tipoBien").value("ESTADO_USO"))
                .andExpect(jsonPath("$.bienes[1].usado").value(true))
                .andReturn();

        // Extraer ID de la donación creada
        String responseContent = result.getResponse().getContentAsString();
        Long idDonacionCreada = objectMapper.readTree(responseContent).get("idDonacion").asLong();

        // Assert JPA: Verificar persistencia completa directa en la Base de Datos mediante EntityManager
        entityManager.flush();
        entityManager.clear();

        Donacion donacionEnBD = entityManager.find(Donacion.class, idDonacionCreada);

        assertThat(donacionEnBD).isNotNull();
        assertThat(donacionEnBD.getDescripcion()).isEqualTo("Donación completa de lácteos y equipamiento de transporte refrigerado");
        assertThat(donacionEnBD.getFechaRegistro()).isEqualTo(LocalDate.now());

        // Verificar datos completos del Donante asociado
        assertThat(donacionEnBD.getDonante()).isNotNull();
        assertThat(donacionEnBD.getDonante().getId()).isEqualTo(idDonante);
        assertThat(donacionEnBD.getDonante().getNombreORazonSocial()).isEqualTo("Empresa Logística Donante S.A.");
        assertThat(donacionEnBD.getDonante().getDocumentoOCuil()).isEqualTo(30712345678L);
        assertThat(donacionEnBD.getDonante().getTipoDonante().name()).isEqualTo("JURIDICO");
        assertThat(donacionEnBD.getDonante().getTipoJuridico().name()).isEqualTo("EMPRESA");
        assertThat(donacionEnBD.getDonante().getRubro()).isEqualTo("Alimentos y Bebidas");
        assertThat(donacionEnBD.getDonante().getDireccion()).isEqualTo("Av. Medrano 951, CABA");

        // Verificar la lista de Bienes asociados y sus relaciones de Subcategoría y Categoría
        assertThat(donacionEnBD.getBienes()).hasSize(2);

        var bien1BD = donacionEnBD.getBienes().stream()
                .filter(b -> b.getTipoBien().name().equals("PERECEDERO"))
                .findFirst()
                .orElse(null);

        assertThat(bien1BD).isNotNull();
        assertThat(bien1BD.getDescripcion()).isEqualTo("Leche Entera Larga Vida 1L - Pack de 12 unidades");
        assertThat(bien1BD.getPath_foto()).isEqualTo("/uploads/bienes/leche_pack12.jpg");
        assertThat(bien1BD.getFechaVencimiento()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(bien1BD.getUsado()).isFalse();

        assertThat(bien1BD.getSubcategoria()).isNotNull();
        assertThat(bien1BD.getSubcategoria().getId()).isEqualTo(idSubcategoria);
        assertThat(bien1BD.getSubcategoria().getNombre()).isEqualTo("Lácteos y Derivados");
        assertThat(bien1BD.getSubcategoria().getUnidad().name()).isEqualTo("LITROS");

        assertThat(bien1BD.getSubcategoria().getCategoria()).isNotNull();
        assertThat(bien1BD.getSubcategoria().getCategoria().getId()).isEqualTo(idCategoria);
        assertThat(bien1BD.getSubcategoria().getCategoria().getNombre()).isEqualTo("Alimentos Frescos y Refrigerados");
    }
}
