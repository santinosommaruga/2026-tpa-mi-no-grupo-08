package ar.edu.utn.frba.ddsi.donaciones.models.repositories.types;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

@Getter
public class RepositorioMemoria<T> implements IRepositorio<T>{

    private Map<Long, T> repositorio;
    private long id = -1; // ver el metodo almacenar, es para que arranque en 0
    public RepositorioMemoria() {
        this.repositorio = new HashMap<>();
    }
    @Override
    public Map<Long, T> obtenerElementos() {
        return this.repositorio;
    }
    @Override
    public void almacenar(T elemento) {
        id++;
        this.repositorio.put(id, elemento);
    }
    @Override
    public void remover(Long id) {
        this.repositorio.remove(id);
    }
    @Override
    public void remover(Predicate<T> condicion) {
        this.repositorio.entrySet().removeIf(elemento -> condicion.test(elemento.getValue()));
    }
    @Override
    public T buscar(Predicate<T> condicion) {
        return this.repositorio.values().stream().filter(condicion).findFirst().orElse(null);
    }
    @Override
    public T buscar(Long id) {
        return this.repositorio.get(id);
    }
}
