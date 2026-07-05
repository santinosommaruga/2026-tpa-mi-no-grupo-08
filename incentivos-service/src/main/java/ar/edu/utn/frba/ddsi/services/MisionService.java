package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;

import java.util.List;

public interface MisionService {
    public List<Mision> buscarMisionesCompletadas(Long id);
}
