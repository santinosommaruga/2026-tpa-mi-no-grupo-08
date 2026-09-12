package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.util.ArrayList;
import java.util.List;

public class SegmentadorDonaciones {

  public List<DonacionSegmentada> segmentarDonacion(Donacion donacion) {
    return  new ArrayList<>();
    /*
    TODO: Aca no existe mas ItemDonacion
    List<ItemDonacion> itemsDonaciones = donacion.getItemsDonacion();
    List<DonacionSegmentada> donacionesSegmentadas = new ArrayList<>();

    for (ItemDonacion item : itemsDonaciones) {
      Bien bienActual = item.getBien();
      Subcategoria subcategoria = bienActual.getSubcategoria();
      DonacionSegmentada existente = null;

      // Buscar si ya existe una DonacionSegmentada con esa subcategoria
      for (DonacionSegmentada ds : donacionesSegmentadas) {
        if (ds.getSubcategoria().equals(subcategoria)) {

          if (esBienCompatibleConGrupo(bienActual, ds)) {
            existente = ds;
            break;
          }
        }
      }

      if (existente != null) {
        // Ya existe: agregar item y actualizar cantidad
        existente.agregarItemDonacion(item);
        // -------- ACA FALTARIA UN CONVERSOR A LA UNIDAD CON LA QUE ESTEMOS TRABAJANDO
        existente.setCantidad(existente.getCantidad() + item.getCantidad());

      } else {
        // No existe: crear nueva
        DonacionSegmentada nueva = new DonacionSegmentada(subcategoria,item.getUnidad(),item.getCantidad());
        nueva.agregarItemDonacion(item);
        donacionesSegmentadas.add(nueva);
      }

    }

    return donacionesSegmentadas;*/

  }


  private boolean esBienCompatibleConGrupo(Bien bienActual, DonacionSegmentada ds) {
    // Tomamos un bien testigo del grupo (el primero) para comparar sus características
    return false;
    /*
    TODO: esCompatibleCon tampoco lo tengo
    if (ds.getItemsDonacion().isEmpty()) {
      return true;
    }
    Bien bienTestigo = ds.getItemsDonacion().getFirst().getBien();

    return bienActual.getTipoBien().esCompatibleCon(bienTestigo.getTipoBien());*/
  }

}


