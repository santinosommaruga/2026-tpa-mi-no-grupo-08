package ar.edu.utn.frba.ddsi.donaciones.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

// Crea al arrancar los índices que JPA no sabe declarar (FULLTEXT de MySQL), si todavía no existen.
@Component
public class IndicesDeBusqueda implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(IndicesDeBusqueda.class);
    private final JdbcTemplate jdbc;

    public IndicesDeBusqueda(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        crearSiNoExiste("donante", "idx_donante_nombre",
                "CREATE FULLTEXT INDEX idx_donante_nombre ON donante (nombre_o_razon_social)");
    }

    private void crearSiNoExiste(String tabla, String indice, String ddl) {
        Integer existe = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.statistics "
                        + "WHERE table_schema = DATABASE() AND table_name = ? AND index_name = ?",
                Integer.class, tabla, indice);
        if (existe != null && existe == 0) {
            jdbc.execute(ddl);
            LOGGER.info("Índice {} creado en la tabla {}", indice, tabla);
        }
    }
}