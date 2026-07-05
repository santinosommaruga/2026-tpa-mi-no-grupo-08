package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import java.util.List;
import java.util.Optional;

public interface GenericRepository<T> {
    List<T> findAll();
    List<T> findByID(List<Long> ids);
    T findByID(Long id);
    T save(T entidad);
    void delete(Long id);
}