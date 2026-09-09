package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;


@Data
public class DonacionSegmentada {
  private Long id;
  private Subcategoria subcategoria;
  private List<Bien> itemsDonacion;
  private Unidad unidad;
  private double cantidad;
  private EstadoDonacionSegmentada estadoDonacion;


  public DonacionSegmentada(Subcategoria subcategoria, Unidad unidad, double cantidad) {
    this.subcategoria = subcategoria;
    this.unidad = unidad;
    this.cantidad = cantidad;
    itemsDonacion = new ArrayList<>();
    this.estadoDonacion = EstadoDonacionSegmentada.EN_DEPOSITO;
  }

  public void agregarItemDonacion(Bien item){
    itemsDonacion.add(item);
  }
  public void marcarComoAsignada(){
    this.estadoDonacion = EstadoDonacionSegmentada.ASIGNADA;
  }
}
