package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;

import java.util.List;
// TODO SACAR
public class DonacionSegmentada {
  private Subcategoria subcategoria;
  private List<ItemDonacion> itemdonacion;
  private Unidad unidad;
  private Long cantidad;

  public DonacionSegmentada(){
    // TODO
  }
}
