package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.models.entities.Ranking.Ranking;
import ar.edu.utn.frba.ddsi.services.RankingService;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/incentivos-service/ranking")
public class RankingMensualController {
    private final RankingService rankingService;
    public RankingMensualController(RankingService rankingService){
        this.rankingService = rankingService;
    }

    @GetMapping("/{mes_anio}")
    public Ranking obtenerRankingMensual(@PathVariable YearMonth mes_anio){

        return rankingService.obtenerRankingMensual(mes_anio);
    }

    @PostMapping
    public Ranking crearRankingMensual(){

        return rankingService.calcularRankingMensual();
    }

    @GetMapping("/top-3/{mes_anio}")
    public Ranking obtenerTopTres(@PathVariable YearMonth mes_anio){

        return rankingService.obtenerTopTres(mes_anio);
    }
}
