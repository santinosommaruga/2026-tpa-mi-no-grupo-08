package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Donante;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Data
public class Donacion {
    private Long id;
    private LocalDateTime fecha;
    private String descripcion;
    private List<ItemDonacion> itemsDonacion;
    private Donante donante;
    private EstadoDonacion estadoDonacion;

    public Donacion(Long id, LocalDateTime fecha, String descripcion, List<ItemDonacion> itemsDonacion, Donante donante, EstadoDonacion estadoDonacion) {
        this.id = id;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.itemsDonacion = itemsDonacion;
        this.donante = donante;
        this.estadoDonacion = estadoDonacion;
        itemsDonacion.forEach(item -> item.setDonacion(this));
    }

    public List<ItemDonacion> agregarItemDonacion(ItemDonacion... items){
        this.itemsDonacion.addAll(Arrays.asList(items));
        return this.itemsDonacion;
    }

    public List<ItemDonacion> removerItemDonacion(Long... ids){
        List<Long> idsABorrar = Arrays.asList(ids);

        this.itemsDonacion.removeIf(item -> idsABorrar.contains(item.getId()));

        return this.itemsDonacion;
    }

}
