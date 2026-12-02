package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.ImpactoDonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.ImpactoMensualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MetricasDonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MisionActualDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MisionCompletadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.PanelImpactoDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.PanelIncentivosDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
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

    // Panel de impacto del perfil: los totales vienen de incentivos y acá se arman las barras del gráfico
    public PanelImpactoDTO panelImpacto(Long idDonante) {
        ImpactoDonanteDTO impacto = incentivosClient.impacto(idDonante);
        String categoria = incentivosClient.metricas(idDonante).categoriaActual();
        List<ImpactoMensualDTO> meses = impacto.evolucion() == null ? List.of() : impacto.evolucion();

        long maximo = meses.stream().mapToLong(ImpactoMensualDTO::donaciones).max().orElse(0);
        List<PanelImpactoDTO.BarraMensualDTO> barras = new ArrayList<>();
        for (int i = 0; i < meses.size(); i++) {
            ImpactoMensualDTO m = meses.get(i);
            YearMonth mes = YearMonth.parse(m.mes());
            int altura = maximo == 0 ? 0 : (int) Math.round(m.donaciones() * 100.0 / maximo);
            barras.add(new PanelImpactoDTO.BarraMensualDTO(MESES_CORTOS[mes.getMonthValue() - 1],
                    nombreMes(mes), m.donaciones(), m.entregadas(), altura, i == meses.size() - 1));
        }

        return new PanelImpactoDTO(impacto, categoria,
                impacto.mesRanking() == null ? null : nombreMes(YearMonth.parse(impacto.mesRanking())),
                barras, variacionMensual(meses));
    }

    // % del mes actual contra el anterior; null si el anterior fue 0 (no hay contra qué comparar)
    private Integer variacionMensual(List<ImpactoMensualDTO> meses) {
        if (meses.size() < 2) return null;
        long anterior = meses.get(meses.size() - 2).donaciones();
        long actual = meses.get(meses.size() - 1).donaciones();
        if (anterior == 0) return null;
        return (int) Math.round((actual - anterior) * 100.0 / anterior);
    }

    private static final String[] MESES_CORTOS = {"Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"};
    private static final String[] MESES = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto",
            "Septiembre", "Octubre", "Noviembre", "Diciembre"};

    private String nombreMes(YearMonth mes) {
        return MESES[mes.getMonthValue() - 1] + " " + mes.getYear();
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
