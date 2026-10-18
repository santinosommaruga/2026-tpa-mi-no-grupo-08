package ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Permiso;

import java.util.List;

public interface PermisoRepository {
    List<Permiso> findAll();
    Permiso findByID(Long idPermiso);
    List<Permiso> findByID(List<Long> idsPermisos);
    Permiso findByNombre(String nombreRol);
    Permiso save(Permiso rol);
    List<Permiso> saveAll(List<Permiso> permisos);
    void delete(Long idPermiso);
}
