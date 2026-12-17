package ar.edu.utn.frba.ddsi.observabilidad;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.TipoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Completitud;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.DonacionesExitosas;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Racha;

import java.util.List;

import java.util.function.Supplier;

// Métricas de negocio del servicio de incentivos. Las etiquetas tienen pocos valores posibles
// (tipo de misión, categoría, resultado): nunca el id del donante, que dispararía la cardinalidad
@Component
public class MetricasIncentivos {
    private final MeterRegistry registry;

    public MetricasIncentivos(MeterRegistry registry) {
        this.registry = registry;
        // Se crean en 0 al arrancar. Si un contador aparece recién con valor 1, increase() de Prometheus
        // no ve el salto 0 → 1 y el panel muestra 0. Además, al reiniciarse el servicio vuelve a haber un 0 de base
        List.of(Racha.class, Completitud.class, HabilDonador.class, DonacionesExitosas.class)
                .forEach(tipo -> misiones(tipo.getSimpleName()));
        for (TipoCategoria categoria : TipoCategoria.values()) {
            ascensos(categoria.name());
        }
        List.of("ok", "error").forEach(this::insignias);
    }

    // tipo: Racha, Completitud, HabilDonador o DonacionesExitosas
    public void misionCompletada(String tipo) {
        misiones(tipo).increment();
    }

    // categoria: la categoría a la que subió el donante
    public void ascensoDeCategoria(String categoria) {
        ascensos(categoria).increment();
    }

    // resultado: ok o error (el flujo de n8n no respondió)
    public void insigniaDifundida(String resultado) {
        insignias(resultado).increment();
    }

    // register() devuelve el contador existente si ya está creado con esas etiquetas: no se duplica
    private Counter misiones(String tipo) {
        return Counter.builder("incentivos.misiones.completadas")
                .description("Misiones completadas por los donantes")
                .tag("tipo", tipo)
                .register(registry);
    }

    private Counter ascensos(String categoria) {
        return Counter.builder("incentivos.categorias.ascensos")
                .description("Donantes que subieron de categoría")
                .tag("categoria", categoria)
                .register(registry);
    }

    private Counter insignias(String resultado) {
        return Counter.builder("incentivos.insignias.difundidas")
                .description("Publicaciones de insignias en la red social")
                .tag("resultado", resultado)
                .register(registry);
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
