package ar.edu.utn.frba.ddsi.controllers;

import ar.edu.utn.frba.ddsi.dtos.DonanteRankingDTO;
import ar.edu.utn.frba.ddsi.dtos.RankingDTO;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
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
    public RankingDTO obtenerRankingMensual(@PathVariable YearMonth mes_anio){

        Ranking ranking = rankingService.obtenerRankingMensual(mes_anio);
        return this.rankingToDTO(ranking);
    }

    @PostMapping
    public RankingDTO crearRankingMensual(){
        Ranking ranking = rankingService.calcularRankingMensual();
        return this.rankingToDTO(ranking);
    }

    @GetMapping("/top-3/{mes_anio}")
    public RankingDTO obtenerTopTres(@PathVariable YearMonth mes_anio){
        Ranking ranking = rankingService.obtenerTopTres(mes_anio);
        return this.rankingToDTO(ranking);
    }

    public RankingDTO rankingToDTO(Ranking ranking){
        return new RankingDTO(ranking.getDonantes().stream().map(d -> this.donanteToDTO(d)).toList(),
                              ranking.getFechaRanking());
    }

    public DonanteRankingDTO donanteToDTO(Donante donante){
        return new DonanteRankingDTO(donante.getId());
    }

}
