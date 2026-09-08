package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.HistorialEstadoDonacion;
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
    private EstadoDonacion estado;
    private List<HistorialEstadoDonacion> historialEstados = new ArrayList<>();

    public ItemDonacion(Long idBien, int cantidad, Unidad unidad, EstadoDonacion estado) {
        this.idBien = idBien;
        this.cantidad = cantidad;
        this.unidad = unidad;
        this.estado = estado;
    }
    public EstadoDonacion getEstado() {
        if (this.historialEstados == null || this.historialEstados.isEmpty()) {
            return this.estado; // Fallback por si no cargó el historial de la BD
        }
        return this.historialEstados.getLast().getEstado();
    }
}