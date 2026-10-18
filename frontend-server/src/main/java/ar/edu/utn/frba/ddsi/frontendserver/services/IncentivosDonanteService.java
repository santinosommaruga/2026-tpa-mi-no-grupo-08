package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MetricasDonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MisionActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MisionCompletadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.PanelIncentivosDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

// Misiones, progreso e insignias del donante
@Service
public class IncentivosDonanteService {
    private final IncentivosClient incentivosClient;

    public IncentivosDonanteService(IncentivosClient incentivosClient) {
        this.incentivosClient = incentivosClient;
    }

    // Si el donante no está en incentivos, el 404 llega al controller y se muestra como aviso
    public PanelIncentivosDTO obtenerPanel(Long idDonante) {
        MetricasDonanteDTO metricas = incentivosClient.metricas(idDonante);

        // Incentivos responde 404 cuando no hay misión en curso: ya completó todas
        MisionActualDTO mision;
        try {
            mision = incentivosClient.misionActual(idDonante);
        } catch (ApiException e) {
            if (e.getStatus() != 404) throw e;
            mision = null;
        }

        List<MisionCompletadaDTO> completadas = incentivosClient.misionesCompletadas(idDonante).stream()
                .sorted(Comparator.comparing(MisionCompletadaDTO::fechaCompletada, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        boolean visibles = !completadas.isEmpty() && !incentivosClient.insigniasVisibles(idDonante).isEmpty();

        String tipo = mision == null ? null : mision.tipoMision();
        return new PanelIncentivosDTO(metricas, mision, nombre(tipo), descripcion(tipo), icono(tipo), completadas, visibles);
    }

    // Para el dashboard alcanza con las métricas (categoría y totales)
    public MetricasDonanteDTO metricas(Long idDonante) {
        return incentivosClient.metricas(idDonante);
    }

    public void cambiarVisibilidadInsignias(Long idDonante, boolean visibles) {
        incentivosClient.cambiarVisibilidadInsignias(idDonante, visibles);
    }

    // tipoMision es el nombre de la clase de la misión en incentivos
    private String nombre(String tipo) {
        if (tipo == null) return null;
        return switch (tipo) {
            case "Racha" -> "Racha de Donaciones";
            case "Completitud" -> "Donante Versátil";
            case "HabilDonador" -> "Gran Impacto";
            case "DonacionesExitosas" -> "Héroe Solidario";
            default -> tipo;
        };
    }

    private String descripcion(String tipo) {
        if (tipo == null) return null;
        return switch (tipo) {
            case "Racha" -> "Doná durante meses consecutivos. La racha se pierde si pasás un mes sin donar.";
            case "Completitud" -> "Doná bienes de distintas categorías.";
            case "HabilDonador" -> "Realizá una donación de gran volumen.";
            case "DonacionesExitosas" -> "Lográ que tus donaciones lleguen a destino.";
            default -> "";
        };
    }

    private String icono(String tipo) {
        if (tipo == null) return null;
        return switch (tipo) {
            case "Racha" -> "📅";
            case "Completitud" -> "🧰";
            case "HabilDonador" -> "🎯";
            case "DonacionesExitosas" -> "🏅";
            default -> "⭐";
        };
    }
}
