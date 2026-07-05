package ar.edu.utn.frba.ddsi.Repositories.impl;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RutaRepositoryImpl implements RutaRepository {
    @Override
    public List<Ruta> traerRutas() {
        return List.of();
    }

    @Override
    public RutaDTO traerRuta(long id) {

        return null;
        //TODO
        //return this.findById(id);
    }

    @Override
    public void crearRuta(Ruta ruta) {

    }

    @Override
    public void modifcarRuta(long id, RutaDTO ruta) {

    }

    @Override
    public void iniciarRuta(long id, RutaDTO ruta) {

    }

    @Override
    public Ruta findById(long id) {
        return null;
    }
}
