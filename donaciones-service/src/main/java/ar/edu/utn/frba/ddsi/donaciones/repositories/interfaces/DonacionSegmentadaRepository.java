package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.EstadoDonacionSegmentada;
import java.util.List;

public interface DonacionSegmentadaRepository {
  DonacionSegmentada save(DonacionSegmentada donacion);
  DonacionSegmentada findById(Long id);
  List<DonacionSegmentada> findByEstado(EstadoDonacionSegmentada estado);
}
