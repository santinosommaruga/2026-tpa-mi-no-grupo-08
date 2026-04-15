package ar.edu.utn.frba.ddsi.donaciones.models.repositories.types;

import java.util.Map;
import java.util.function.Predicate;

public interface IRepositorio<T> {
    void almacenar(T elemento);
    void remover(Long id);
    void remover(Predicate<T> condicion);
    Map<Long, T> obtenerElementos();
    T buscar(Predicate<T> condicion);
    T buscar(Long id);
}
