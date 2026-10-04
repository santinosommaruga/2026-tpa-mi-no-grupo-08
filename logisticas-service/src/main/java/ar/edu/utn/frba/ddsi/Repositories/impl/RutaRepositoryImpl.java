package ar.edu.utn.frba.ddsi.Repositories.impl;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class RutaRepositoryImpl implements RutaRepository {
    List<Ruta> rutas = new ArrayList<>();
    @Override
    public List<Ruta> traerRutas() {
        return List.of();
    }

    @Override
    public RutaDTO traerRuta(String id) {

        return null;
        //TODO
        //return this.findById(id);
    }

    @Override
    public void crearRuta(Ruta ruta) {

    }

    @Override
    public void modifcarRuta(String id, RutaDTO ruta) {

    }

    @Override
    public void iniciarRuta(String id, RutaDTO ruta) {

    }

    @Override
    public Ruta findById(String id) {
        return rutas.stream().filter(entidad -> entidad.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }

    @Override
    public Ruta save(Ruta ruta) {
        if(ruta.getId() == null) {
            ruta.setId(new ObjectId().toHexString());
            rutas.add(ruta);
            return ruta;
        }
        delete(ruta.getId());
        rutas.add(ruta);
        return ruta;
    }
    @Override
    public void delete(String id) {
        Ruta ruta = findById(id);
        rutas.remove(ruta);
    }
}
