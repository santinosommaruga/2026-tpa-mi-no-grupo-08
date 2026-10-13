package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;

import java.util.List;

public interface DonacionRepository {

    // Inserta o actualiza (por id) la copia local de las donaciones traídas del servicio de Donaciones
    List<Donacion> saveAll(List<Donacion> donaciones);
}
