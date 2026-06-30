package ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import lombok.Data;

import java.util.List;

@Data
public class DonacionesExitosas extends Mision {

    private Integer cantidadDonacionesExitosasNecesarias;

    public void setCantidadDonacionesExitosasNecesarias(int cantidadDonacionesExitosasNecesarias) {
        if (cantidadDonacionesExitosasNecesarias <= 0) {
            throw new RuntimeException("La cantidad de donaciones exitosas necesarias deben ser mayor que 0");
        }
        this.cantidadDonacionesExitosasNecesarias = cantidadDonacionesExitosasNecesarias;
    }

    @Override
    public Integer progreso(Donante donante){

        List<Donacion> donacionesDonante = donante.getDonaciones();

        if (donacionesDonante == null || donacionesDonante.isEmpty()) {
            return 0;
        }

        List<EstadoDonacion> estadoDonaciones = donacionesDonante.stream().map(donacion -> donacion.getEstado()).toList();

        List<EstadoDonacion> donacionesCompletadas = estadoDonaciones.stream().filter(estadoDonacion -> estadoDonacion.equals(EstadoDonacion.ENTREGADA)).toList();

        Integer cantidadDonacionesExitosas = donacionesCompletadas.size();

        return Math.min(((cantidadDonacionesExitosas*100)/cantidadDonacionesExitosasNecesarias), 100);
    }

}
