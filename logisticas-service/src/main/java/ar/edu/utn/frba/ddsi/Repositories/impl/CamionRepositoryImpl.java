package ar.edu.utn.frba.ddsi.Repositories.impl;

import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CamionRepositoryImpl implements CamionRepository {
    List<Camion> camiones = new ArrayList<>();

    @Override
    public Camion findById(String id) {
        return camiones.stream().filter(entidad -> entidad.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }

    @Override
    public Camion findByPatente(String patente) {
        return this.findAll().stream()
                .filter(camion -> patente.equalsIgnoreCase(camion.getPatente()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Camion> findAll() {
        return new ArrayList<>(camiones);
    }

    @Override
    public Camion save(Camion camion) {
        if(camion.getId() == null) {
            camion.setId(new ObjectId().toHexString());
            camiones.add(camion);
            return camion;
        }
        delete(camion.getId());
        camiones.add(camion);
        return camion;
    }
    @Override
    public void delete(String id) {
        Camion camion = findById(id);
        camiones.remove(camion);
    }
}
