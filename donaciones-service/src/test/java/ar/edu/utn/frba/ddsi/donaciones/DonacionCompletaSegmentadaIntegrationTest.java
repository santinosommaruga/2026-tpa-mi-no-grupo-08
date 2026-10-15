package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DimensionesDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.CambioEstadoDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("default")
public class DonacionCompletaSegmentadaIntegrationTest {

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
            entityManager.clear();
        } catch (Exception e) {
            System.err.println("Advertencia durante la presiembra en DB: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Flujo Completo: Crear Donación -> Segmentar Bienes -> Transicionar Estados e Historial de Entregas -> Validar Controllers y DB")
    @Transactional
    // Descomentar esto si se quiere probar en la db @Rollback(value = false)
    void testFlujoCompleto_DonacionYSegmentadasConEstadosYEntregas() throws Exception {
        // =========================================================================
        // PASO 1: Presiembra y Creación de Donación Padre (POST /donaciones)
        // =========================================================================
        Long idDonante = 100L;
        Long idCategoria = 100L;
        Long idSubcategoria = 100L;

        sembrarEntidadesCompletasEnBD(idDonante, idCategoria, idSubcategoria);

        CategoriaRequest categoriaRequest = new CategoriaRequest(idCategoria, "Alimentos Frescos y Refrigerados");
        SubcategoriaRequest subcategoriaRequest = new SubcategoriaRequest(idSubcategoria, categoriaRequest, "Lácteos y Derivados", "LITROS");

        BienRequest bien1 = new BienRequest(
                null,
                subcategoriaRequest,
                "Leche Entera Larga Vida 1L - Pack de 12 unidades",
                "/uploads/bienes/leche_pack12.jpg",
                "PERECEDERO",
                LocalDate.of(2026, 12, 31),
                false
        );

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
                "Donación completa de lácteos y equipamiento refrigerado",
                List.of(bien1, bien2)
        );

        MvcResult resultDonacion = mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donacionRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String jsonDonacion = resultDonacion.getResponse().getContentAsString();
        var donacionNode = objectMapper.readTree(jsonDonacion);

        Long idDonacionCreada = donacionNode.get("idDonacion").asLong();
        Long idBien1 = donacionNode.get("bienes").get(0).get("idBien").asLong();
        Long idBien2 = donacionNode.get("bienes").get(1).get("idBien").asLong();

        assertThat(idDonacionCreada).isNotNull();
        assertThat(idBien1).isNotNull();
        assertThat(idBien2).isNotNull();

        // =========================================================================
        // PASO 2: Población de Donaciones Segmentadas (POST /donaciones/segmentadas)
        // Cada bien de la donación se convierte en una Donación Segmentada (Estado inicial: EN_DEPOSITO)
        // =========================================================================
        
        // Donación Segmentada para el Bien 1 (Pack de Leche)
        DonacionSegmentadaRequest reqSegmentada1 = new DonacionSegmentadaRequest(
                null,
                idBien1,
                idSubcategoria,
                idDonacionCreada,
                idDonante,
                "LITROS",
                12.0f,
                12.5,
                new DimensionesDTO(0.3, 0.4, 0.3)
        );

        MvcResult resultSeg1 = mockMvc.perform(post("/donaciones/segmentadas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqSegmentada1)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDonacionSegmentada").exists())
                .andExpect(jsonPath("$.idDonacion").value(idDonacionCreada))
                .andExpect(jsonPath("$.idDonante").value(idDonante))
                .andExpect(jsonPath("$.idSubcategoria").value(idSubcategoria))
                .andExpect(jsonPath("$.idBien").value(idBien1))
                .andExpect(jsonPath("$.cantidad").value(12.0))
                .andExpect(jsonPath("$.unidad").value("LITROS"))
                .andExpect(jsonPath("$.peso").value(12.5))
                .andExpect(jsonPath("$.dimensiones.alto").value(0.3))
                .andExpect(jsonPath("$.estado").value("EN_DEPOSITO")) // Estado inicial por defecto
                .andReturn();

        Long idDonacionSegmentada1 = objectMapper.readTree(resultSeg1.getResponse().getContentAsString())
                .get("idDonacionSegmentada").asLong();

        // Donación Segmentada para el Bien 2 (Contenedor Térmico)
        DonacionSegmentadaRequest reqSegmentada2 = new DonacionSegmentadaRequest(
                null,
                idBien2,
                idSubcategoria,
                idDonacionCreada,
                idDonante,
                "UNIDADES",
                1.0f,
                3.0,
                new DimensionesDTO(0.5, 0.5, 0.6)
        );

        MvcResult resultSeg2 = mockMvc.perform(post("/donaciones/segmentadas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqSegmentada2)))
                .andExpect(status().isOk())
                .andReturn();

        Long idDonacionSegmentada2 = objectMapper.readTree(resultSeg2.getResponse().getContentAsString())
                .get("idDonacionSegmentada").asLong();

        // =========================================================================
        // PASO 3: Transiciones de Estado Administrativo (POST /donaciones/segmentadas/{id}/estado)
        // Secuencia lógica: EN_DEPOSITO -> ASIGNADA -> LISTA
        // =========================================================================

        // 3.1 Transición a ASIGNADA (desde EN_DEPOSITO)
        mockMvc.perform(post("/donaciones/segmentadas/{id}/estado", idDonacionSegmentada1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CambioEstadoDonacionSegmentadaRequest(
                                idDonacionSegmentada1,
                                "ASIGNADA",
                                "Asignada exitosamente al Comedor Comunitario San Cayetano"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADA"));

        // 3.2 Transición a LISTA (desde ASIGNADA)
        mockMvc.perform(post("/donaciones/segmentadas/{id}/estado", idDonacionSegmentada1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CambioEstadoDonacionSegmentadaRequest(
                                idDonacionSegmentada1,
                                "LISTA",
                                "Empaquetada y lista para carga en depósito central"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("LISTA"));

        // =========================================================================
        // PASO 4: Transiciones de Estado de Entrega Logística (POST /donaciones/segmentadas/{id}/entrega/estado)
        // Secuencia logística: LISTA -> EN_CAMINO -> ENTREGADA
        // =========================================================================

        // 4.1 Cambio de estado de entrega 1: EN_CAMINO (desde LISTA)
        mockMvc.perform(post("/donaciones/segmentadas/{id}/entrega/estado", idDonacionSegmentada1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CambioEstadoEntregaDonacionSegmentadaRequest(
                                idDonacionSegmentada1,
                                55L, // idCamion
                                "EN_CAMINO",
                                "Salida del camión #55 desde el centro Logístico",
                                List.of("/fotos/evidencia_salida_camion55.jpg"),
                                null
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_CAMINO"))
                .andExpect(jsonPath("$.idCamion").value(55L));

        // 4.2 Cambio de estado de entrega 2: ENTREGADA (desde EN_CAMINO)
        mockMvc.perform(post("/donaciones/segmentadas/{id}/entrega/estado", idDonacionSegmentada1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CambioEstadoEntregaDonacionSegmentadaRequest(
                                idDonacionSegmentada1,
                                55L, // idCamion
                                "ENTREGADA",
                                "Recepcionada y conformada sin observaciones",
                                List.of("/fotos/acta_recepcion_firmada.jpg", "/fotos/bienes_recibidos_comedor.jpg"),
                                "Carlos Rodríguez (Coordinador del Comedor)"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADA"))
                .andExpect(jsonPath("$.personaQueRecibio").value("Carlos Rodríguez (Coordinador del Comedor)"))
                .andExpect(jsonPath("$.fotos.length()").value(2));

        // =========================================================================
        // PASO 5: Verificación mediante GET de Controllers (Endpoints REST)
        // =========================================================================

        // 5.1 GET /donaciones/segmentadas/{id} -> Verificar recurso general
        mockMvc.perform(get("/donaciones/segmentadas/{id}", idDonacionSegmentada1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDonacionSegmentada").value(idDonacionSegmentada1))
                .andExpect(jsonPath("$.estado").value("ENTREGADA"))
                .andExpect(jsonPath("$.historialEstados.historialEstados.length()").value(3)) // EN_DEPOSITO, ASIGNADA, LISTA
                .andExpect(jsonPath("$.historialEntregas.historialEstadoEntregas.length()").value(2)); // EN_CAMINO, ENTREGADA

        // 5.2 GET /donaciones/segmentadas/{id}/estado -> Estado administrativo
        mockMvc.perform(get("/donaciones/segmentadas/{id}/estado", idDonacionSegmentada1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("LISTA"))
                .andExpect(jsonPath("$.descripcion").value("Empaquetada y lista para carga en depósito central"));

        // 5.3 GET /donaciones/segmentadas/{id}/historial-estados -> Historial de estados generales
        mockMvc.perform(get("/donaciones/segmentadas/{id}/historial-estados", idDonacionSegmentada1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.historialEstados").isArray())
                .andExpect(jsonPath("$.historialEstados.length()").value(3));

        // 5.4 GET /donaciones/segmentadas/{id}/entrega/estado -> Estado actual de entrega
        mockMvc.perform(get("/donaciones/segmentadas/{id}/entrega/estado", idDonacionSegmentada1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADA"))
                .andExpect(jsonPath("$.idCamion").value(55L))
                .andExpect(jsonPath("$.personaQueRecibio").value("Carlos Rodríguez (Coordinador del Comedor)"));

        // 5.5 GET /donaciones/segmentadas/{id}/entrega/historial-estados -> Historial de entregas
        mockMvc.perform(get("/donaciones/segmentadas/{id}/entrega/historial-estados", idDonacionSegmentada1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.historialEstadoEntregas").isArray())
                .andExpect(jsonPath("$.historialEstadoEntregas.length()").value(2));

        // =========================================================================
        // PASO 6: Verificación Profunda JPA / Base de Datos via EntityManager
        // =========================================================================
        entityManager.flush();
        entityManager.clear();

        // 6.1 Verificar Donación Padre
        Donacion donacionBD = entityManager.find(Donacion.class, idDonacionCreada);
        assertThat(donacionBD).isNotNull();
        assertThat(donacionBD.getBienes()).hasSize(2);

        // 6.2 Verificar Donación Segmentada 1 en Base de Datos
        DonacionSegmentada seg1BD = entityManager.find(DonacionSegmentada.class, idDonacionSegmentada1);
        assertThat(seg1BD).isNotNull();
        assertThat(seg1BD.getDonacion().getId()).isEqualTo(idDonacionCreada);
        assertThat(seg1BD.getDonante().getId()).isEqualTo(idDonante);
        assertThat(seg1BD.getBien().getId()).isEqualTo(idBien1);
        assertThat(seg1BD.getSubcategoria().getId()).isEqualTo(idSubcategoria);
        assertThat(seg1BD.getCantidad()).isEqualTo(12.0f);
        assertThat(seg1BD.getUnidad().name()).isEqualTo("LITROS");
        assertThat(seg1BD.getEstadoActual().name()).isEqualTo("ENTREGADA");

        // Validar historial de estados administrativos en BD (EN_DEPOSITO, ASIGNADA, LISTA)
        assertThat(seg1BD.getHistorialEstados()).hasSize(3);
        assertThat(seg1BD.getHistorialEstados().get(0).getEstado().name()).isEqualTo("EN_DEPOSITO");
        assertThat(seg1BD.getHistorialEstados().get(1).getEstado().name()).isEqualTo("ASIGNADA");
        assertThat(seg1BD.getHistorialEstados().get(2).getEstado().name()).isEqualTo("LISTA");

        // Validar historial de entregas logísticas en BD (EN_CAMINO, ENTREGADA)
        assertThat(seg1BD.getHistorialEntregas()).hasSize(2);

        var entregaFinalBD = seg1BD.getHistorialEntregas().get(1);
        assertThat(entregaFinalBD.getEstado().name()).isEqualTo("ENTREGADA");
        assertThat(entregaFinalBD.getIdCamion()).isEqualTo(55L);
        assertThat(entregaFinalBD.getPersonaQueRecibio()).isEqualTo("Carlos Rodríguez (Coordinador del Comedor)");
        assertThat(entregaFinalBD.getFotosEvidencia())
                .containsExactlyInAnyOrder("/fotos/acta_recepcion_firmada.jpg", "/fotos/bienes_recibidos_comedor.jpg");

        // 6.3 Verificar Donación Segmentada 2 en Base de Datos
        DonacionSegmentada seg2BD = entityManager.find(DonacionSegmentada.class, idDonacionSegmentada2);
        assertThat(seg2BD).isNotNull();
        assertThat(seg2BD.getBien().getId()).isEqualTo(idBien2);
        assertThat(seg2BD.getCantidad()).isEqualTo(1.0f);
        assertThat(seg2BD.getUnidad().name()).isEqualTo("UNIDADES");
        assertThat(seg2BD.getEstadoActual().name()).isEqualTo("EN_DEPOSITO");
    }
}
