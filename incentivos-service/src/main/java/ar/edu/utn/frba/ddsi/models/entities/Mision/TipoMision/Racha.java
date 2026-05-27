package ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class Racha extends Mision {
    private Insignia insignia;
    private Boolean completada;
    private Integer cantidadMesesParaRacha;

    public void setCantidadMesesParaRacha(Integer cantidadMesesParaRacha) {

        if(cantidadMesesParaRacha <= 0){
            throw new RuntimeException("La cantidad de meses necesarios debe ser mayor que 0");
        }

        this.cantidadMesesParaRacha = cantidadMesesParaRacha;
    }

    @Override
    public Integer progreso(Donante donante){

        if(donante.getDonaciones() == null || donante.getDonaciones().isEmpty()){
            return 0;
        }

        List<LocalDate> fechaDonaciones = donante.getDonaciones().stream().map(Donacion::getFecha).toList();

        List<YearMonth> mesesDonacionesHechas = fechaDonaciones.stream().map(YearMonth::from).distinct().sorted().collect(Collectors.toList());

        if(mesesDonacionesHechas.getLast().equals(YearMonth.now().minusMonths(1))){
            int maxRacha = 0;
            int rachaActual = 0;
            YearMonth mesAnterior = null;

            for (YearMonth mesActual : mesesDonacionesHechas) {
                if (mesAnterior == null) {
                    rachaActual = 1;
                } else if (mesAnterior.plusMonths(1).equals(mesActual)) {
                    rachaActual++;
                } else {
                    rachaActual = 1;
                }

                if (rachaActual > maxRacha) {
                    maxRacha = rachaActual;
                }
                mesAnterior = mesActual;
            }

            return Math.min(100, (maxRacha*100)/this.cantidadMesesParaRacha);
        }
        else{
            return 0;
        }


    }

}
