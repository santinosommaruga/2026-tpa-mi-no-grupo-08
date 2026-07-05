package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;

public interface BienRepository extends GenericRepository<Bien> {
    Bien findOrCreate(BienRequest bien);
}
