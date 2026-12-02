package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.CategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EntregaRecibida;
import ar.edu.utn.frba.ddsi.repositories.spring.EntregaRecibidaRepositorySpringData;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Completitud;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.DonacionesExitosas;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Racha;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.converters.YearMonthConverter;
import ar.edu.utn.frba.ddsi.repositories.spring.DonacionRepositorySpringData;
import ar.edu.utn.frba.ddsi.repositories.spring.DonanteRepositorySpringData;
import ar.edu.utn.frba.ddsi.repositories.spring.InsigniaRepositorySpringData;
import ar.edu.utn.frba.ddsi.repositories.spring.MisionRepositorySpringData;
import ar.edu.utn.frba.ddsi.repositories.spring.PosicionRankingRepositorySpringData;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Valida el mapeo JPA y las consultas de los repositorios sin necesitar una base MySQL levantada
class MapeoJpaTest {

    private static final List<Class<?>> ENTIDADES = List.of(
            Donante.class, Categoria.class, Mision.class, Completitud.class, DonacionesExitosas.class,
            HabilDonador.class, Racha.class, Insignia.class, Donacion.class, ItemDonacion.class,
            Bien.class, SubcategoriaBien.class, CategoriaBien.class, PosicionRanking.class, YearMonthConverter.class, EntregaRecibida.class);

    private static final List<Class<?>> REPOSITORIOS = List.of(
            DonanteRepositorySpringData.class, DonacionRepositorySpringData.class, MisionRepositorySpringData.class,
            InsigniaRepositorySpringData.class, PosicionRankingRepositorySpringData.class,
            EntregaRecibidaRepositorySpringData.class);

    // DDL generado para MySQL: sirve como referencia para el DER físico
    private static final Path DDL = Path.of("target", "ddl-incentivos.sql");

    private static StandardServiceRegistry registry;
    private static SessionFactory sessionFactory;

    @BeforeAll
    static void armarMetadata() throws Exception {
        Files.deleteIfExists(DDL);
        registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.dialect", "org.hibernate.dialect.MySQLDialect")
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
                .applySetting("hibernate.physical_naming_strategy", "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy")
                .applySetting("jakarta.persistence.schema-generation.scripts.action", "create")
                .applySetting("jakarta.persistence.schema-generation.scripts.create-target", DDL.toString())
                .applySetting("hibernate.hbm2ddl.delimiter", ";")
                .applySetting("hibernate.format_sql", "true")
                .build();
        MetadataSources sources = new MetadataSources(registry);
        ENTIDADES.forEach(sources::addAnnotatedClass);
        Metadata metadata = sources.buildMetadata();
        sessionFactory = metadata.buildSessionFactory();
    }

    @AfterAll
    static void cerrar() {
        sessionFactory.close();
        StandardServiceRegistryBuilder.destroy(registry);
    }

    @Test
    void elEsquemaMySqlSeGeneraSinErrores() throws Exception {
        String ddl = Files.readString(DDL);
        for (String tabla : List.of("donante", "categoria", "mision", "insignia", "donacion",
                "item_donacion", "bien", "subcategoria_bien", "categoria_bien", "ranking_mensual")) {
            assertTrue(ddl.contains("create table " + tabla + " "), "falta la tabla " + tabla);
        }
        assertTrue(ddl.contains("mes varchar(7) not null"), "el mes del ranking tiene que guardarse como texto");
        assertTrue(ddl.contains("insignias_visibles bit"), "las columnas tienen que seguir la convención de nombres de Spring");
    }

    @Test
    void lasQueriesDeLosRepositoriosSonJpqlValido() {
        try (Session session = sessionFactory.openSession()) {
            for (Class<?> repositorio : REPOSITORIOS) {
                for (Method metodo : repositorio.getDeclaredMethods()) {
                    Query query = metodo.getAnnotation(Query.class);
                    if (query == null) continue;
                    if (metodo.isAnnotationPresent(Modifying.class)) {
                        assertDoesNotThrow(() -> session.createMutationQuery(query.value()), metodo.getName());
                    } else {
                        assertDoesNotThrow(() -> session.createQuery(query.value()), metodo.getName());
                    }
                }
            }
        }
    }

    @Test
    void lasConsultasDerivadasDeLosRepositoriosSonValidas() {
        try (EntityManager entityManager = sessionFactory.createEntityManager()) {
            JpaRepositoryFactory factory = new JpaRepositoryFactory(entityManager);
            for (Class<?> repositorio : REPOSITORIOS) {
                assertDoesNotThrow(() -> factory.getRepository(repositorio), repositorio.getSimpleName());
            }
        }
    }
}
