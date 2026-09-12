package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.Stack;

@Data
@AllArgsConstructor
public class Necesidad {
    private Long id;
    private LocalDate fechaRegistro;
    private Subcategoria subcategoria;
    private String descripcion;
    private Solicitud solicitud;
    private int cantidad;
    private Unidad unidad;
    private TipoEstadoNecesidad estadoNecesidad;
    private Stack<EstadoNecesidad> historialEstados;

    public void agregarEstado(EstadoNecesidad nuevoEstado) {
        this.historialEstados.push(nuevoEstado);
    }
    public void marcarComoCubierta(){
        this.estadoNecesidad = TipoEstadoNecesidad.CUBIERTA;
    }
}