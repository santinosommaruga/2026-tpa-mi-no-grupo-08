package ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.util.List;

@Data
public class HabilDonador extends Mision {

    private int cantidadBienesNecesaria;

    public void setCantidadBienesNecesaria(int cantidadBienesNecesaria) {
        if (cantidadBienesNecesaria <= 0) {
            throw new RuntimeException("La cantidad de bienes necesaria debe ser mayor que 0");
        }
        this.cantidadBienesNecesaria = cantidadBienesNecesaria;
    }

    @Override
    public Integer progreso(Donante donante){

        List<Donacion> donacionesDonante = donante.getDonaciones();

        if (donacionesDonante == null || donacionesDonante.isEmpty()) {
            return 0;
        }

        int maxBienesEnUnaDonacion = donacionesDonante.stream()
                .mapToInt(donacion -> donacion.getItemsDonacion().stream()
                        .mapToInt(item -> item.getCantidad().intValue())
                        .sum())
                .max()
                .orElse(0);

        return Math.min((maxBienesEnUnaDonacion * 100) / cantidadBienesNecesaria, 100);

    }

}
