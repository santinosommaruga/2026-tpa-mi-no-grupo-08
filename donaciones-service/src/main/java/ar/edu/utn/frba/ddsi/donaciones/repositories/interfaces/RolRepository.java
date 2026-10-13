package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios.Rol;

import java.util.List;

public interface RolRepository {
    List<Rol> findAll();
    Rol findByID(Long idRol);
    List<Rol> findByID(List<Long> idsRoles);
    Rol findByNombre(String nombreRol);
    Rol save(Rol rol);
    List<Rol> saveAll(List<Rol> roles);
    void delete(Long idRol);
}
