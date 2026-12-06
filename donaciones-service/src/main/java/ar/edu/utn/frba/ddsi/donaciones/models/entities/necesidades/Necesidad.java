package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

@Entity
@Table(name = "Necesidad")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Necesidad {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Subcategoria_ID")
    private Subcategoria subcategoria;

    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Solicitud_ID")
    private Solicitud solicitud;

    private int cantidad;

    private Double cantidadCubierta = 0.0;

    @Enumerated(EnumType.STRING)
    private Unidad unidad;

    @Enumerated(EnumType.STRING)
    private TipoEstadoNecesidad tipoEstadoNecesidad;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "Necesidad_ID")
    @OrderBy("timestamp ASC")
    private List<EstadoNecesidad> historialEstados = new ArrayList<>();

    public void agregarEstado(EstadoNecesidad nuevoEstado) {
        this.historialEstados.add(nuevoEstado);
    }

    public void marcarComoCubierta() {
        this.tipoEstadoNecesidad = TipoEstadoNecesidad.CUBIERTA;
    }

    public void actualizarCobertura(Double cantidadEntregada) {
        this.cantidadCubierta = (this.cantidadCubierta == null ? 0.0 : this.cantidadCubierta) + cantidadEntregada;
        if (this.cantidadCubierta >= this.cantidad) {
            this.tipoEstadoNecesidad = TipoEstadoNecesidad.CUBIERTA;
        } else {
            this.tipoEstadoNecesidad = TipoEstadoNecesidad.PARCIALMENTE_CUBIERTA;
        }
    }
}