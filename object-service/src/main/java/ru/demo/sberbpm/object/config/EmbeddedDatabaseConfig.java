package ru.demo.sberbpm.object.config;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Встроенный PostgreSQL: стартует вместе с приложением на пустом каталоге данных
 * и останавливается при закрытии контекста (Ctrl+C, SIGTERM). Слушает только localhost.
 */
@Configuration
public class EmbeddedDatabaseConfig {

    @Bean(destroyMethod = "close")
    public EmbeddedPostgres embeddedPostgres(@Value("${app.db.port}") int port) throws IOException {
        return EmbeddedPostgres.builder()
                .setPort(port)
                .setServerConfig("listen_addresses", "localhost")
                // Встроенная локаль PostgreSQL 17: регистр и порядок букв не зависят от настроек системы
                .setLocaleConfig("locale", "C")
                .setLocaleConfig("locale-provider", "builtin")
                .setLocaleConfig("builtin-locale", "C.UTF-8")
                .setCleanDataDirectory(true)
                .start();
    }

    @Bean
    public DataSource dataSource(EmbeddedPostgres postgres) {
        return DataSourceBuilder.create()
                .url(postgres.getJdbcUrl("postgres", "postgres"))
                .build();
    }
}
