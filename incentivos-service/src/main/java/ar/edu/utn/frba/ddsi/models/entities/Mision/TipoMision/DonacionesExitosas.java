package ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;

import java.util.List;

@Data
@Entity
@DiscriminatorValue("DONACIONES_EXITOSAS")
public class DonacionesExitosas extends Mision {

    @Column(name = "cantidad_donaciones_exitosas_necesarias")
    private Integer cantidadDonacionesExitosasNecesarias;

    public void setCantidadDonacionesExitosasNecesarias(int cantidadDonacionesExitosasNecesarias) {
        if (cantidadDonacionesExitosasNecesarias <= 0) {
            throw new IllegalArgumentException("La cantidad de donaciones exitosas necesarias deben ser mayor que 0");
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

        List<EstadoDonacion> donacionesCompletadas = estadoDonaciones.stream().filter(estadoDonacion -> EstadoDonacion.ENTREGADA.equals(estadoDonacion)).toList();

        Integer cantidadDonacionesExitosas = donacionesCompletadas.size();

        return Math.min(((cantidadDonacionesExitosas*100)/cantidadDonacionesExitosasNecesarias), 100);
    }

}
