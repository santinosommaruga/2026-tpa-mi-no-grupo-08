package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Data
public class Donacion {
    private Long id;
    private Donante donante;
    private LocalDateTime fecha;
    private String descripcion;
    private List<ItemDonacion> itemsDonacion;

    public Donacion(Long id, Donante donante, LocalDateTime fecha, String descripcion, List<ItemDonacion> itemsDonacion) {
        this.id = id;
        this.donante = donante;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.itemsDonacion = itemsDonacion;
    }

    public List<ItemDonacion> agregarItemDonacion(ItemDonacion... items) {
        this.itemsDonacion.addAll(Arrays.asList(items));
        return this.itemsDonacion;
    }

    public List<ItemDonacion> removerItemDonacion(Long... ids) {
        List<Long> idsABorrar = Arrays.asList(ids);
        this.itemsDonacion.removeIf(item -> idsABorrar.contains(item.getId()));
        return this.itemsDonacion;
    }
}
