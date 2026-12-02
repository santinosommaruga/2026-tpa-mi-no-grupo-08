package ar.edu.utn.frba.ddsi.observabilidad;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

// Métricas de negocio del servicio de incentivos. Las etiquetas tienen pocos valores posibles
// (tipo de misión, categoría, resultado): nunca el id del donante, que dispararía la cardinalidad
@Component
public class MetricasIncentivos {
    private final MeterRegistry registry;

    public MetricasIncentivos(MeterRegistry registry) {
        this.registry = registry;
    }

    // tipo: Racha, Completitud, HabilDonador o DonacionesExitosas
    public void misionCompletada(String tipo) {
        Counter.builder("incentivos.misiones.completadas")
                .description("Misiones completadas por los donantes")
                .tag("tipo", tipo)
                .register(registry).increment();
    }

    // categoria: la categoría a la que subió el donante
    public void ascensoDeCategoria(String categoria) {
        Counter.builder("incentivos.categorias.ascensos")
                .description("Donantes que subieron de categoría")
                .tag("categoria", categoria)
                .register(registry).increment();
    }

    // resultado: ok o error (el flujo de n8n no respondió)
    public void insigniaDifundida(String resultado) {
        Counter.builder("incentivos.insignias.difundidas")
                .description("Publicaciones de insignias en la red social")
                .tag("resultado", resultado)
                .register(registry).increment();
    }

    // origen: programado (cron) o demanda (botón del admin / endpoint)
    public <T> T medirCalculoDeRanking(String origen, Supplier<T> calculo) {
        return Timer.builder("incentivos.ranking.calculo")
                .description("Duración del cálculo del ranking mensual")
                .tag("origen", origen)
                .register(registry)
                .record(calculo);
    }
}
