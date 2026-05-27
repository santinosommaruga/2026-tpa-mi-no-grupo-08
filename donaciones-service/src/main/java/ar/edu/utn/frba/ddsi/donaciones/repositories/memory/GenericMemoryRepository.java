package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.GenericRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class GenericMemoryRepository<T> implements GenericRepository<T> {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<T> entidades = new ArrayList<>();
    protected abstract Long getID(T entidad);
    protected abstract void setID(T entidad, Long id);
    @Override
    public List<T> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public T findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el Repositorio"));
    }
    @Override
    public T save(T entidad) {
        if(getID(entidad) == null) {
            setID(entidad, generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(getID(entidad));
        entidades.add(entidad);
        return entidad;
    }
    @Override
    public void delete(Long id) {
        T entidad = findByID(id);
        entidades.remove(entidad);
    }
}
