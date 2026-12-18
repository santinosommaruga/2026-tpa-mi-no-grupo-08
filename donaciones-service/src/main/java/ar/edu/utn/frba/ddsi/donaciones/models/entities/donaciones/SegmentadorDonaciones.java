package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class SegmentadorDonaciones {

  public List<DonacionSegmentada> segmentarDonacion(Donacion donacion) {

    List<ItemDonacion> itemsADonar = donacion.getItemsADonar();
    List<DonacionSegmentada> donacionesSegmentadas = new ArrayList<>();

    for (ItemDonacion item : itemsADonar) {
      Subcategoria subcategoria = item.getBien().getSubcategoria();

      // Busco si ya existe el grupo compatible
      Optional<DonacionSegmentada> existenteOpt = donacionesSegmentadas.stream()
          .filter(ds -> ds.getSubcategoria().equals(subcategoria))
          .filter(ds -> esCompatibleConGrupo(item, ds))
          .findFirst();

      if (existenteOpt.isPresent()) {
        // Ya existe: acumulamos
        DonacionSegmentada existente = existenteOpt.get();
        existente.agregarCantidad(item.getCantidad());
        existente.agregarItemDonacion(item);
        existente.sumarBulto(item);

      } else {
        // No existe: creamos nueva DonacionSegmentada
        DonacionSegmentada nueva = new DonacionSegmentada(
            donacion,
            subcategoria,
            donacion.getDonante(),
            subcategoria.getUnidad(),
            item.getCantidad()
        );
        nueva.agregarItemDonacion(item);
        nueva.sumarBulto(item);
        donacionesSegmentadas.add(nueva);
      }
    }
    return donacionesSegmentadas;
  }


  private boolean esCompatibleConGrupo(ItemDonacion itemDonacion, DonacionSegmentada ds) {
    // Tomamos un itemDonacion testigo del grupo (el primero) para comparar sus características
    if (ds.getItemsADonar().isEmpty()) {
      return true;
    }
    ItemDonacion itemTestigo = ds.getItemsADonar().getFirst();
    return itemDonacion.esCompatibleCon(itemTestigo);
  }

}

