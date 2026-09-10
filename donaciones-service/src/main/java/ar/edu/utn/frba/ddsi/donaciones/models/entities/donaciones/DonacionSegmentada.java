package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.HistorialEntregaDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.HistorialEstadoDonacion;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
@Data
@AllArgsConstructor
public class DonacionSegmentada {
  private Long id;
  private Bien bien;
  private Subcategoria subcategoria;
  private Donacion donacion;
  private Donante donante;
  private EstadoDonacion estadoActual;
  private Unidad unidad;
  private float cantidad;
  private LocalDate fechaRegistro;
  private List<HistorialEntregaDonacion> historialEntregas;
  private List<HistorialEstadoDonacion> historialEstados;
}
