package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoEntregaDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.Stack;

@Data
@AllArgsConstructor
public class DonacionSegmentada {
  private Long id;
  private Bien bien;
  private Subcategoria subcategoria;
  private Donacion donacion;
  private Donante donante;
  private TipoEstadoDonacion estadoActual;
  private Unidad unidad;
  private Float cantidad;
  private LocalDate fechaRegistro;
  private Stack<EstadoEntregaDonacionSegmentada> historialEntregas;
  private Stack<EstadoDonacionSegmentada> historialEstados;

  public void agregarEstado(EstadoDonacionSegmentada estadoDonacionSegmentada) {
    this.historialEstados.push(estadoDonacionSegmentada);
  }
  public void agregarEstadoEntrega(EstadoEntregaDonacionSegmentada estadoEntregaDonacionSegmentada) {
    this.historialEntregas.push(estadoEntregaDonacionSegmentada);
  }
public void marcarComoAsignada(){
    this.estadoActual = TipoEstadoDonacion.ASIGNADA;
}
}
