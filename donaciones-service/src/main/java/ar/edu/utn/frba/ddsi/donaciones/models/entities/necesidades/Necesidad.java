package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.trazabilidad.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoPlazoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.TipoSolicitud;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "necesidad")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Necesidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subcategoria_id")
    private Subcategoria subcategoria;

    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id")
    private Solicitud solicitud;

    private int cantidad;

    private Double cantidadCubierta = 0.0;

    @Enumerated(EnumType.STRING)
    private Unidad unidad;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_actual")
    private TipoEstadoNecesidad tipoEstadoNecesidad;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "necesidad_id")
    @OrderBy("timestamp ASC")
    private List<EstadoNecesidad> historialEstados = new ArrayList<>();

    // Inicio del período vigente (solo importa en las recurrentes)
    private LocalDate fechaInicioPeriodo;

    public void agregarEstado(EstadoNecesidad nuevoEstado) {
        this.historialEstados.add(nuevoEstado);
    }

    public void marcarComoCubierta() {
        this.tipoEstadoNecesidad = TipoEstadoNecesidad.CUBIERTA;
    }

    // Al asignarle una donación: queda cubierta solo si lo asignado alcanza lo que falta.
    // Si no, queda parcialmente cubierta y sigue activa para recibir otras donaciones.
    // La cantidad cubierta recién se suma cuando la donación se entrega (actualizarCobertura)
    public void registrarAsignacion(Double cantidadAsignada) {
        double asignada = cantidadAsignada == null ? 0.0 : cantidadAsignada;
        this.tipoEstadoNecesidad = asignada >= this.cantidadRestante()
                ? TipoEstadoNecesidad.CUBIERTA
                : TipoEstadoNecesidad.PARCIALMENTE_CUBIERTA;
    }

    public void actualizarCobertura(Double cantidadEntregada) {
        this.cantidadCubierta = (this.cantidadCubierta == null ? 0.0 : this.cantidadCubierta) + cantidadEntregada;
        if (this.cantidadCubierta >= this.cantidad) {
            this.tipoEstadoNecesidad = TipoEstadoNecesidad.CUBIERTA;
        } else {
            this.tipoEstadoNecesidad = TipoEstadoNecesidad.PARCIALMENTE_CUBIERTA;
        }
    }

    // Vuelve al estado que corresponde según lo realmente entregado (por ejemplo, si una entrega falla)
    public void recalcularEstadoPorCobertura() {
        double cubierta = this.cantidadCubierta == null ? 0.0 : this.cantidadCubierta;
        if (cubierta >= this.cantidad) {
            this.tipoEstadoNecesidad = TipoEstadoNecesidad.CUBIERTA;
        } else if (cubierta > 0) {
            this.tipoEstadoNecesidad = TipoEstadoNecesidad.PARCIALMENTE_CUBIERTA;
        } else {
            this.tipoEstadoNecesidad = TipoEstadoNecesidad.NO_CUBIERTA;
        }
    }

    // Cuánto falta para cubrir la cantidad pedida (nunca negativo)
    public double cantidadRestante() {
        double cubierta = this.cantidadCubierta == null ? 0.0 : this.cantidadCubierta;
        return Math.max(0.0, this.cantidad - cubierta);
    }

    public boolean esRecurrente() {
        return this.solicitud != null && this.solicitud.getTipoSolicitud() == TipoSolicitud.RECURRENTE;
    }

    // Una recurrente "vence" cuando llega la fecha en que arranca el período siguiente
    public boolean periodoVencido(LocalDate hoy) {
        if (!this.esRecurrente()) return false;
        TipoPlazoSolicitud plazo = this.solicitud.getTipoPlazoSolicitud();
        LocalDate inicio = this.fechaInicioPeriodo != null ? this.fechaInicioPeriodo : this.fechaRegistro;
        if (plazo == null || inicio == null) return false;
        LocalDate proximoInicio = plazo.siguienteInicio(inicio);
        return proximoInicio != null && !hoy.isBefore(proximoInicio);
    }

    // Arranca un período nuevo: vuelve a pedir la cantidad completa
    public void renovarPeriodo(LocalDate hoy) {
        this.cantidadCubierta = 0.0;
        this.tipoEstadoNecesidad = TipoEstadoNecesidad.NO_CUBIERTA;
        this.fechaInicioPeriodo = hoy;
    }
}
