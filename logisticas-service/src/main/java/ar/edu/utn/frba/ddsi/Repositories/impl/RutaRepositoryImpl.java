package ar.edu.utn.frba.ddsi.Repositories.impl;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;

import java.util.List;

public class RutaRepositoryImpl implements RutaRepository {
    @Override
    public List<Ruta> traerRutas() {
        return List.of();
    }

    @Override
    public RutaDTO traerRuta() {
        return null;
    }

    @Override
    public void crearRuta(Ruta ruta) {

    }

    @Override
    public void modifcarRuta(long id, Ruta ruta) {

    }
}
