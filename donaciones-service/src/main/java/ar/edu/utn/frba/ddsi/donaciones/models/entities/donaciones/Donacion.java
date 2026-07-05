package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class Donacion {
    private Long id;
    private Long idDonante;
    private LocalDate fecha;
    private String descripcion;

    public Donacion(Long idDonante, LocalDate fecha, String descripcion) {
        this.idDonante = idDonante;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }
    public void actualizar(DonacionRequest request, List<ItemDonacion> itemsDonados, Donante donante) {
        this.fecha = request.fecha();
        this.descripcion = request.descripcion();
    }
}
