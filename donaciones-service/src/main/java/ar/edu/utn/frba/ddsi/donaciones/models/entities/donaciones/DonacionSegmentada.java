package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "donacion_segmentada")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DonacionSegmentada {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Donacion_ID")
  private Donacion donacion;

  @ManyToMany
  @JoinTable(
          name = "donacion_segmentada_item_donacion",
          joinColumns = @JoinColumn(name = "donacion_segmentada_id"),
          inverseJoinColumns = @JoinColumn(name = "item_donacion_id")
  )
  private List<ItemDonacion> itemsADonar = new ArrayList<>();

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Subcategoria_ID")
  private Subcategoria subcategoria;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "Donante_ID")
  private Donante donante;

  @Enumerated(EnumType.STRING)
  private TipoEstadoDonacion estadoActual;

  @Enumerated(EnumType.STRING)
  private Unidad unidad;

  private Double cantidad;
  // Datos físicos del bulto, necesarios para planificar las rutas en Logística
  private Double peso; // kg
  @Embedded
  private Dimensiones dimensiones;

  private LocalDate fechaRegistro;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "DonacionSegmentada_ID")
  @OrderBy("timestamp ASC")
  private List<EstadoEntregaDonacionSegmentada> historialEntregas = new ArrayList<>();

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "DonacionSegmentada_ID")
  @OrderBy("timestamp ASC")
  private List<EstadoDonacionSegmentada> historialEstados = new ArrayList<>();

  public DonacionSegmentada(Donacion donacion, Subcategoria subcategoria, Donante donante, Unidad unidad, Double cantidad) {
    this.donacion = donacion;
    this.subcategoria = subcategoria;
    this.donante = donante;
    this.unidad = unidad;
    this.cantidad = cantidad;
    this.fechaRegistro = LocalDate.now();
    this.estadoActual = TipoEstadoDonacion.EN_DEPOSITO;
  }


  public void agregarEstado(EstadoDonacionSegmentada estado) {
    this.historialEstados.add(estado);
  }

  public void agregarEstadoEntrega(EstadoEntregaDonacionSegmentada estadoEntrega) {
    this.historialEntregas.add(estadoEntrega);
  }

  public void marcarComoAsignada() {
    this.estadoActual = TipoEstadoDonacion.ASIGNADA;
    this.agregarEstado(new EstadoDonacionSegmentada(null, null, this.estadoActual, LocalDateTime.now(), null));
  }

  public void agregarItemDonacion(ItemDonacion item) {
    this.itemsADonar.add(item);
  }

  public void agregarCantidad(Double cantidad) {
    this.cantidad += cantidad;
  }

  public void sumarBulto(ItemDonacion item) {
    if (item.getPeso() != null) {
      this.peso = (this.peso == null ? 0 : this.peso) + item.getPeso();
    }
    Dimensiones bulto = item.getDimensiones();
    if (bulto == null) return;
    if (this.dimensiones == null) {
      this.dimensiones = new Dimensiones(bulto.getAlto(), bulto.getAncho(), bulto.getProfundidad());
      return;
    }
    this.dimensiones = new Dimensiones(
        sumar(this.dimensiones.getAlto(), bulto.getAlto()),
        mayor(this.dimensiones.getAncho(), bulto.getAncho()),
        mayor(this.dimensiones.getProfundidad(), bulto.getProfundidad()));
  }

  private static Double sumar(Double a, Double b) {
    if (a == null) return b;
    if (b == null) return a;
    return a + b;
  }

  private static Double mayor(Double a, Double b) {
    if (a == null) return b;
    if (b == null) return a;
    return Math.max(a, b);
  }

}
