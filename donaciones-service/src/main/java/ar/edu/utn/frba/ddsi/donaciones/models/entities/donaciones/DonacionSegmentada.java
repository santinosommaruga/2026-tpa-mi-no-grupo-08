package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import java.util.List;

public class DonacionSegmentada {
  private Subcategoria subcategoria;
  private List<ItemDonacion> itemdonacion;
  private Unidad unidad;
  private Long cantidad;

  public DonacionSegmentada(){
    // TODO
  }
}
