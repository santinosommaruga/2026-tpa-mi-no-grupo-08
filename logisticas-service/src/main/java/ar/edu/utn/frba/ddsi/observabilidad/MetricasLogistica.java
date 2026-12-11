package ar.edu.utn.frba.ddsi.observabilidad;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MetricasLogistica {
    private final MeterRegistry registry;

    public MetricasLogistica(MeterRegistry registry) {
        this.registry = registry;
    }

    public void cambioDeEstado(String estado, String resultado) {
        Counter.builder("logistica.donaciones.estados")
                .description("Cambios de estado de las donaciones informados a donaciones")
                .tag("estado", estado)
                .tag("resultado", resultado)
                .register(registry).increment();
    }

    public void entregasSinAsignar(int cantidad) {
        Counter.builder("logistica.planificacion.sin.asignar")
                .description("Entregas que el planificador externo no pudo asignar a una ruta")
                .register(registry).increment(cantidad);
    }

    public void ubicacionRecibida(String resultado) {
        Counter.builder("logistica.ubicaciones.recibidas")
                .description("Ubicaciones GPS recibidas de los camiones")
                .tag("resultado", resultado)
                .register(registry).increment();
    }
}
