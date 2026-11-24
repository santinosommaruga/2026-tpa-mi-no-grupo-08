package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.MesRankingDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.PodioDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos.RankingDTO;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

// Ranking mensual de donantes para el admin
@Service
public class RankingService {
    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR"));
    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    // Meses anteriores que se muestran en el historial
    private static final int MESES_HISTORIAL = 6;

    private final IncentivosClient incentivosClient;

    public RankingService(IncentivosClient incentivosClient) {
        this.incentivosClient = incentivosClient;
    }

    // Meses con ranking, del más reciente al más viejo
    public List<MesRankingDTO> mesesConRanking() {
        return incentivosClient.mesesConRanking().stream()
                .map(this::parsear)
                .filter(m -> m != null)
                .sorted(Comparator.reverseOrder())
                .map(this::aMes)
                .toList();
    }

    public RankingDTO ranking(String mes) {
        return incentivosClient.ranking(mes);
    }

    // Podio de los meses anteriores al seleccionado
    public List<PodioDTO> historial(List<MesRankingDTO> meses, String mesSeleccionado) {
        return meses.stream()
                .filter(m -> !m.clave().equals(mesSeleccionado))
                .limit(MESES_HISTORIAL)
                .map(m -> new PodioDTO(m, incentivosClient.topTres(m.clave()).posiciones()))
                .toList();
    }

    // Podio del ranking más reciente, para el dashboard; null si todavía no hay rankings
    public PodioDTO ultimoPodio() {
        List<MesRankingDTO> meses = mesesConRanking();
        if (meses.isEmpty()) return null;
        MesRankingDTO ultimo = meses.get(0);
        return new PodioDTO(ultimo, incentivosClient.topTres(ultimo.clave()).posiciones());
    }

    // Calcula a demanda el ranking del mes pedido; si no viene o no es válido, el del mes en curso
    public MesRankingDTO calcular(String mes) {
        YearMonth ym = parsear(mes);
        if (ym == null) ym = YearMonth.now(ZONA);
        incentivosClient.calcularRanking(ym.toString());
        return aMes(ym);
    }

    public MesRankingDTO mesEnCurso() {
        return aMes(YearMonth.now(ZONA));
    }

    // Valida el mes pedido por la URL (?mes=2026-09); si no es válido, devuelve null
    public String normalizarMes(String mes) {
        YearMonth ym = parsear(mes);
        return ym == null ? null : ym.toString();
    }

    private YearMonth parsear(String mes) {
        if (mes == null) return null;
        try {
            return YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private MesRankingDTO aMes(YearMonth ym) {
        String etiqueta = ym.format(FORMATO_MES);
        return new MesRankingDTO(ym.toString(), Character.toUpperCase(etiqueta.charAt(0)) + etiqueta.substring(1));
    }
}
