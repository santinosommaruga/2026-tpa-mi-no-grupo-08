package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Stack;
@Entity
@Table(name = "DonacionSegmentada")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DonacionSegmentada {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Bien_ID")
  private Bien bien;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Subcategoria_ID")
  private Subcategoria subcategoria;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Donacion_ID")
  private Donacion donacion;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Donante_ID")
  private Donante donante;

  @Enumerated(EnumType.STRING)
  private TipoEstadoDonacion estadoActual;

  @Enumerated(EnumType.STRING)
  private Unidad unidad;
  private Float cantidad;
  // Datos físicos del bulto, necesarios para planificar las rutas en Logística
  private Double peso; // kg
  @Embedded
  private Dimensiones dimensiones;
  private LocalDate fechaRegistro;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "DonacionSegmentada_ID")
  @OrderBy("timestamp ASC")
  private List<EstadoEntregaDonacionSegmentada> historialEntregas;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "DonacionSegmentada_ID")
  @OrderBy("timestamp ASC")
  private List<EstadoDonacionSegmentada> historialEstados;

  public void agregarEstado(EstadoDonacionSegmentada estado) {
    this.historialEstados.add(estado);
  }

  public void agregarEstadoEntrega(EstadoEntregaDonacionSegmentada estadoEntrega) {
    this.historialEntregas.add(estadoEntrega);
  }
public void marcarComoAsignada(){
    this.estadoActual = TipoEstadoDonacion.ASIGNADA;
}
}
