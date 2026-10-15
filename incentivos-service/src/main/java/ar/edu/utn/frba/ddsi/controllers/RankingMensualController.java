package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.dtos.PosicionRankingDTO;
import ar.edu.utn.frba.ddsi.dtos.RankingDTO;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.services.RankingService;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/incentivos-service/ranking")
public class RankingMensualController {
    private final RankingService rankingService;
    public RankingMensualController(RankingService rankingService){
        this.rankingService = rankingService;
    }

    @GetMapping
    public List<String> obtenerMesesConRanking(){
        return rankingService.mesesConRanking().stream().map(YearMonth::toString).toList();
    }

    @GetMapping("/{mes_anio}")
    public RankingDTO obtenerRankingMensual(@PathVariable YearMonth mes_anio){

        Ranking ranking = rankingService.obtenerRankingMensual(mes_anio);
        return this.rankingToDTO(ranking);
    }

    @PostMapping
    public RankingDTO crearRankingMensual(@RequestParam(name = "mes", required = false) YearMonth mes){
        Ranking ranking = mes == null
                ? rankingService.calcularRankingDelMesAnterior()
                : rankingService.calcularRankingMensual(mes);
        return this.rankingToDTO(ranking);
    }

    @GetMapping("/top-3/{mes_anio}")
    public RankingDTO obtenerTopTres(@PathVariable YearMonth mes_anio){
        Ranking ranking = rankingService.obtenerTopTres(mes_anio);
        return this.rankingToDTO(ranking);
    }

    @GetMapping("/{mes_anio}/donantes/{id_donante}")
    public PosicionRankingDTO obtenerPosicionDelDonante(@PathVariable YearMonth mes_anio, @PathVariable Long id_donante){
        return this.posicionToDTO(rankingService.posicionDelDonante(mes_anio, id_donante));
    }

    public RankingDTO rankingToDTO(Ranking ranking){
        return new RankingDTO(ranking.getMes().toString(),
                              ranking.getPosiciones().stream().map(p -> this.posicionToDTO(p)).toList());
    }

    public PosicionRankingDTO posicionToDTO(PosicionRanking posicion){
        return new PosicionRankingDTO(posicion.getPosicion(), posicion.getIdDonante(),
                                      posicion.getNombreUsuario(), posicion.getMisionesCompletadas());
    }

}
