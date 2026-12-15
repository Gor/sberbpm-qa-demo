package ru.demo.sberbpm.object.config;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.context.ServletWebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Единственное сообщение при запуске: адреса, по которым можно открыть сервер и базу. */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartupLogger {

    private final EmbeddedPostgres postgres;

    @EventListener
    public void onWebServerStarted(ServletWebServerInitializedEvent event) {
        int httpPort = event.getWebServer().getPort();
        log.info("""
                object-service запущен
                  реестр:  http://localhost:{}
                  Swagger: http://localhost:{}/swagger-ui
                  база:    jdbc:postgresql://localhost:{}/postgres (пользователь postgres)""",
                httpPort, httpPort, postgres.getPort());
    }
}
