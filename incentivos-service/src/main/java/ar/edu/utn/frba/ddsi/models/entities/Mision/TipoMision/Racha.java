package ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;

import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

@Data
@Entity
@DiscriminatorValue("RACHA")
public class Racha extends Mision {
    @Column(name = "cantidad_meses_para_racha")
    private Integer cantidadMesesParaRacha;

    public void setCantidadMesesParaRacha(Integer cantidadMesesParaRacha) {

        if(cantidadMesesParaRacha <= 0){
            throw new IllegalArgumentException("La cantidad de meses necesarios debe ser mayor que 0");
        }

        this.cantidadMesesParaRacha = cantidadMesesParaRacha;
    }

    @Override
    public Integer progreso(Donante donante){

        if(donante.getDonaciones() == null || donante.getDonaciones().isEmpty()) {
            return 0;
        }

        List<YearMonth> mesesConDonacion = donante.getDonaciones().stream()
                .map(Donacion::getFecha)
                .filter(Objects::nonNull)
                .map(YearMonth::from)
                .distinct()
                .sorted()
                .toList();

        if (mesesConDonacion.isEmpty()) {

            return 0;

        }


        YearMonth ultimoMes = mesesConDonacion.getLast();
        YearMonth mesActual = YearMonth.now();

        // Si el ultimo mes con donacion es mas viejo que el mes pasado, la racha se corto.
        if (ultimoMes.isBefore(mesActual.minusMonths(1))) {
            return 0;
        }

        // Racha vigente: meses consecutivos contando hacia atras desde el ultimo mes con donacion.
        int rachaActual = 1;
        for (int i = mesesConDonacion.size() - 1; i > 0; i--) {
            if (mesesConDonacion.get(i - 1).plusMonths(1).equals(mesesConDonacion.get(i))) {
                rachaActual++;
            } else {
                break;
            }
        }

        return Math.min(100, (rachaActual * 100) / this.cantidadMesesParaRacha);

    }

}
