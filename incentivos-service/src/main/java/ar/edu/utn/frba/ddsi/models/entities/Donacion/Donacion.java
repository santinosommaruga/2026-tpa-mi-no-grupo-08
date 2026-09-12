package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class Donacion {
    private Long uuid;
    private LocalDate fecha;
    private List<ItemDonacion> itemsDonacion;
    private EstadoDonacion estado;

}
