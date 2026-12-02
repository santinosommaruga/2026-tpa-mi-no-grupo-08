package ar.edu.utn.frba.ddsi.observabilidad;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

// Conecta el appender OTEL de logback-spring.xml con el OpenTelemetry que arma Spring Boot,
// así los logs salen por OTLP junto con las métricas y las trazas
@Component
public class OpenTelemetryLogsConfig implements InitializingBean {
    private final OpenTelemetry openTelemetry;

    public OpenTelemetryLogsConfig(OpenTelemetry openTelemetry) {
        this.openTelemetry = openTelemetry;
    }

    @Override
    public void afterPropertiesSet() {
        OpenTelemetryAppender.install(openTelemetry);
    }
}
