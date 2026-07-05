package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ItemDonacion {
    private Long id;
    private Long idDonacion;
    private Long idDonante;
    private Long idBien;
    private int cantidad;
    private Unidad unidad;
    private EstadoItemDonacion estado;
    private List<HistorialEstadoDonacion> historialEstados = new ArrayList<>();

    public ItemDonacion(Long idBien, int cantidad, Unidad unidad, EstadoItemDonacion estado) {
        this.idBien = idBien;
        this.cantidad = cantidad;
        this.unidad = unidad;
        this.estado = estado;
    }
    public EstadoItemDonacion getEstado() {
        if (this.historialEstados == null || this.historialEstados.isEmpty()) {
            return this.estado; // Fallback por si no cargó el historial de la BD
        }
        return this.historialEstados.getLast().getEstado();
    }
}