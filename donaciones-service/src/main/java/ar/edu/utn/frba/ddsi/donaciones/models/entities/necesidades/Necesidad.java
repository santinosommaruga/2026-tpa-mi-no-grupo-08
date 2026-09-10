package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.HistorialEstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.PlazoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class Necesidad {
    private Long id;
    private Subcategoria subcategoria;
    private String descripcion;
    private Solicitud solicitud;
    LocalDate fechaRegistro;
    private int cantidad;
    private Unidad unidad;
    private EstadoNecesidad estado;
    private List<HistorialEstadoNecesidad> historialEstados;
}