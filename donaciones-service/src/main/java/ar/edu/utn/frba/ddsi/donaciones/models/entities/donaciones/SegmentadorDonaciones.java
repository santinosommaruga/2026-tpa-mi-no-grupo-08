package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;

import java.util.ArrayList;
import java.util.List;

public class SegmentadorDonaciones {

  public List<DonacionSegmentada> segmentarDonacion(Donacion donacion) {

    List<Bien> bienes = donacion.getBienes();
    List<DonacionSegmentada> donacionesSegmentadas = new ArrayList<>();

    for (Bien bien : bienes) {
      Subcategoria subcategoria = bien.getSubcategoria();
      DonacionSegmentada existente = null;

      // Buscar si ya existe una DonacionSegmentada con esa subcategoria
      for (DonacionSegmentada ds : donacionesSegmentadas) {
        if (ds.getSubcategoria().equals(subcategoria)) {
          // TODO: Acá tengo que cambiar la lógica (esBienCompatibleConGrupo), ya los TipoBien no son un objeto, es un enum.
          if (esBienCompatibleConGrupo(bien, ds)) {
            existente = ds;
            break;
          }
        }
      }

      if (existente != null) {
        // Ya existe: agregar item y actualizar cantidad
        // TODO: hay que modificar la DonacionSegmentada (tiene que tener una lista de Bienes)
        existente.agregarItemDonacion(item);
        // -------- ACA FALTARIA UN CONVERSOR A LA UNIDAD CON LA QUE ESTEMOS TRABAJANDO
        existente.setCantidad(existente.getCantidad() + bien.getCantidad());

      } else {
        // No existe: crear nueva
        DonacionSegmentada nueva = new DonacionSegmentada(subcategoria,bien.getSubcategoria().getUnidad(), bien.getCantidad());
        nueva.agregarBien(bien);
        donacionesSegmentadas.add(nueva);
      }

    }

    return donacionesSegmentadas;

  }


  private boolean esBienCompatibleConGrupo(Bien bienActual, DonacionSegmentada ds) {
    // Tomamos un bien testigo del grupo (el primero) para comparar sus características
    return false;
    /*
    TODO: esCompatibleCon hay que agregarlo al Bien (tiene que verificar, pasandole otro bien, si son compatibles, es decir si tienen la misma subcategoria y condiciones (vencimiento, estado de uso, etc.))
    if (ds.getItemsDonacion().isEmpty()) {
      return true;
    }
    Bien bienTestigo = ds.getItemsDonacion().getFirst().getBien();

    return bienActual.getTipoBien().esCompatibleCon(bienTestigo.getTipoBien());*/
  }

}


